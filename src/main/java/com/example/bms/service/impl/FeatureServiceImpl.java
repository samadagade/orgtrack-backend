package com.example.bms.service.impl;

import com.example.bms.dto.feature.*;
import com.example.bms.entity.Feature;
import com.example.bms.entity.Project;
import com.example.bms.entity.enums.PricingType;
import com.example.bms.exception.AccessDeniedAppException;
import com.example.bms.exception.BadRequestAppException;
import com.example.bms.exception.NotFoundAppException;
import com.example.bms.mapper.FeatureMapper;
import com.example.bms.repository.FeatureRepository;
import com.example.bms.repository.ProjectRepository;
import com.example.bms.security.TenantContext;
import com.example.bms.security.UserPrincipal;
import com.example.bms.service.FeatureService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class FeatureServiceImpl implements FeatureService {

  private final FeatureRepository featureRepo;
  private final ProjectRepository projectRepo;
  private final FeatureMapper mapper;

  @Override
  public FeatureResponse create(FeatureCreateRequest req) {
    UserPrincipal up = requireAuth();
    if (up.getRole().name().equals("CLIENT_USER")) {
      throw new AccessDeniedAppException("CLIENT_USER has read-only access");
    }

    Project project = resolveProjectWithinTenant(req.projectId(), up);

    validatePricing(req.pricingType(), req.fixedPrice(), req.hourlyRate(), req.hours());

    Feature f = Feature.builder()
        .name(req.name())
        .projectId(project.getId())
        .companyId(project.getCompanyId())
        .pricingType(req.pricingType())
        .fixedPrice(req.fixedPrice())
        .hourlyRate(req.hourlyRate())
        .hours(req.hours())
        .build();

    Feature saved = featureRepo.save(f);
    recalcProjectTotal(project.getId(), project.getCompanyId());
    return mapper.toResponse(saved);
  }

  @Override
  @Transactional(readOnly = true)
  public FeatureResponse getById(Long id) {
    UserPrincipal up = requireAuth();
    Feature f = findFeatureWithinTenant(id, up);
    return mapper.toResponse(f);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<FeatureResponse> list(Long projectId, Pageable pageable) {
    UserPrincipal up = requireAuth();
    if (isSuperAdmin(up)) {
      if (projectId == null) {
        return featureRepo.findAll(pageable).map(mapper::toResponse);
      }
      return featureRepo.findAllByProjectId(projectId, pageable).map(mapper::toResponse);
    }

    Long companyId = requireTenantCompanyId();
    if (projectId == null) {
      return featureRepo.findAllByCompanyId(companyId, pageable).map(mapper::toResponse);
    }
    return featureRepo.findAllByCompanyIdAndProjectId(companyId, projectId, pageable).map(mapper::toResponse);
  }

  @Override
  public FeatureResponse update(Long id, FeatureUpdateRequest req) {
    UserPrincipal up = requireAuth();
    if (up.getRole().name().equals("CLIENT_USER")) {
      throw new AccessDeniedAppException("CLIENT_USER has read-only access");
    }

    Feature f = findFeatureWithinTenant(id, up);
    validatePricing(req.pricingType(), req.fixedPrice(), req.hourlyRate(), req.hours());

    f.setName(req.name());
    f.setPricingType(req.pricingType());
    f.setFixedPrice(req.fixedPrice());
    f.setHourlyRate(req.hourlyRate());
    f.setHours(req.hours());

    Feature saved = featureRepo.save(f);
    recalcProjectTotal(f.getProjectId(), f.getCompanyId());
    return mapper.toResponse(saved);
  }

  @Override
  public void delete(Long id) {
    UserPrincipal up = requireAuth();
    if (up.getRole().name().equals("CLIENT_USER")) {
      throw new AccessDeniedAppException("CLIENT_USER has read-only access");
    }

    Feature f = findFeatureWithinTenant(id, up);
    Long projectId = f.getProjectId();
    Long companyId = f.getCompanyId();
    featureRepo.delete(f);
    recalcProjectTotal(projectId, companyId);
  }

  private void validatePricing(PricingType type, BigDecimal fixedPrice, BigDecimal hourlyRate, BigDecimal hours) {
    if (type == PricingType.FIXED) {
      if (fixedPrice == null) throw new BadRequestAppException("fixedPrice is required for FIXED pricing");
      if (fixedPrice.signum() < 0) throw new BadRequestAppException("fixedPrice cannot be negative");
    } else {
      if (hourlyRate == null || hours == null) throw new BadRequestAppException("hourlyRate and hours are required for HOURLY pricing");
      if (hourlyRate.signum() < 0 || hours.signum() < 0) throw new BadRequestAppException("hourlyRate/hours cannot be negative");
    }
  }

  private void recalcProjectTotal(Long projectId, Long companyId) {
    List<Feature> features = featureRepo.findAllByCompanyIdAndProjectId(companyId, projectId);

    BigDecimal total = BigDecimal.ZERO;
    for (Feature f : features) {
      total = total.add(featureCost(f));
    }

    Project p = projectRepo.findByIdAndCompanyId(projectId, companyId)
        .orElseThrow(() -> new NotFoundAppException("Project not found for recalculation"));

    p.setTotalCost(total);
    projectRepo.save(p);
  }

  private BigDecimal featureCost(Feature f) {
    if (f.getPricingType() == PricingType.FIXED) {
      return f.getFixedPrice() == null ? BigDecimal.ZERO : f.getFixedPrice();
    }
    BigDecimal rate = f.getHourlyRate() == null ? BigDecimal.ZERO : f.getHourlyRate();
    BigDecimal hrs = f.getHours() == null ? BigDecimal.ZERO : f.getHours();
    return rate.multiply(hrs);
  }

  private Feature findFeatureWithinTenant(Long id, UserPrincipal up) {
    if (isSuperAdmin(up)) {
      return featureRepo.findById(id).orElseThrow(() -> new NotFoundAppException("Feature not found"));
    }
    return featureRepo.findByIdAndCompanyId(id, requireTenantCompanyId())
        .orElseThrow(() -> new NotFoundAppException("Feature not found"));
  }

  private Project resolveProjectWithinTenant(Long projectId, UserPrincipal up) {
    if (isSuperAdmin(up)) {
      return projectRepo.findById(projectId).orElseThrow(() -> new NotFoundAppException("Project not found"));
    }
    return projectRepo.findByIdAndCompanyId(projectId, requireTenantCompanyId())
        .orElseThrow(() -> new NotFoundAppException("Project not found"));
  }

  private boolean isSuperAdmin(UserPrincipal up) {
    return up.getRole().name().equals("SUPER_ADMIN");
  }

  private Long requireTenantCompanyId() {
    Long cid = TenantContext.getCompanyId();
    if (cid == null) throw new AccessDeniedAppException("Tenant companyId missing");
    return cid;
  }

  private UserPrincipal requireAuth() {
    Object p = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    if (!(p instanceof UserPrincipal up)) throw new AccessDeniedAppException("Unauthorized");
    return up;
  }
}
