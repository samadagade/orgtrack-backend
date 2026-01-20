package com.example.bms.service.impl;

import com.example.bms.dto.project.*;
import com.example.bms.entity.Client;
import com.example.bms.entity.Project;
import com.example.bms.entity.enums.ProjectStatus;
import com.example.bms.exception.AccessDeniedAppException;
import com.example.bms.exception.BadRequestAppException;
import com.example.bms.exception.NotFoundAppException;
import com.example.bms.mapper.ProjectMapper;
import com.example.bms.repository.ClientRepository;
import com.example.bms.repository.ProjectRepository;
import com.example.bms.security.TenantContext;
import com.example.bms.security.UserPrincipal;
import com.example.bms.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectServiceImpl implements ProjectService {

  private final ProjectRepository projectRepo;
  private final ClientRepository clientRepo;
  private final ProjectMapper mapper;

  @Override
  public ProjectResponse create(ProjectCreateRequest req) {
    UserPrincipal up = requireAuth();
    if (up.getRole().name().equals("CLIENT_USER")) {
      throw new AccessDeniedAppException("CLIENT_USER has read-only access");
    }

    Client client = resolveClientWithinTenant(req.clientId(), up);

    Project p = Project.builder()
        .name(req.name())
        .clientId(client.getId())
        .companyId(client.getCompanyId())
        .status(ProjectStatus.DRAFT)
        .totalCost(BigDecimal.ZERO)
        .build();

    return mapper.toResponse(projectRepo.save(p));
  }

  @Override
  @Transactional(readOnly = true)
  public ProjectResponse getById(Long id) {
    UserPrincipal up = requireAuth();
    Project p = findProjectWithinTenant(id, up);
    return mapper.toResponse(p);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<ProjectResponse> list(Long clientId, Pageable pageable) {
    UserPrincipal up = requireAuth();
    if (isSuperAdmin(up)) {
      if (clientId == null) {
        return projectRepo.findAll(pageable).map(mapper::toResponse);
      }
      return projectRepo.findAllByClientId(clientId, pageable).map(mapper::toResponse);
    }

    Long companyId = requireTenantCompanyId();
    if (clientId == null) {
      return projectRepo.findAllByCompanyId(companyId, pageable).map(mapper::toResponse);
    }
    return projectRepo.findAllByCompanyIdAndClientId(companyId, clientId, pageable).map(mapper::toResponse);
  }

  @Override
  public ProjectResponse update(Long id, ProjectUpdateRequest req) {
    UserPrincipal up = requireAuth();
    if (up.getRole().name().equals("CLIENT_USER")) {
      throw new AccessDeniedAppException("CLIENT_USER has read-only access");
    }

    Project p = findProjectWithinTenant(id, up);
    p.setName(req.name());
    return mapper.toResponse(projectRepo.save(p));
  }

  @Override
  public ProjectResponse updateStatus(Long id, ProjectStatusUpdateRequest req) {
    UserPrincipal up = requireAuth();
    if (up.getRole().name().equals("CLIENT_USER")) {
      throw new AccessDeniedAppException("CLIENT_USER has read-only access");
    }

    Project p = findProjectWithinTenant(id, up);
    validateTransition(p.getStatus(), req.status());
    p.setStatus(req.status());
    return mapper.toResponse(projectRepo.save(p));
  }

  @Override
  public void delete(Long id) {
    UserPrincipal up = requireAuth();
    if (up.getRole().name().equals("CLIENT_USER")) {
      throw new AccessDeniedAppException("CLIENT_USER has read-only access");
    }

    Project p = findProjectWithinTenant(id, up);
    projectRepo.delete(p);
  }

  private void validateTransition(ProjectStatus from, ProjectStatus to) {
    boolean ok =
        (from == ProjectStatus.DRAFT && to == ProjectStatus.ACTIVE) ||
        (from == ProjectStatus.ACTIVE && to == ProjectStatus.COMPLETED) ||
        (from == ProjectStatus.COMPLETED && to == ProjectStatus.ARCHIVED);

    if (!ok) {
      throw new BadRequestAppException("Invalid status transition: " + from + " -> " + to);
    }
  }

  private Client resolveClientWithinTenant(Long clientId, UserPrincipal up) {
    if (isSuperAdmin(up)) {
      return clientRepo.findById(clientId).orElseThrow(() -> new NotFoundAppException("Client not found"));
    }
    Long companyId = requireTenantCompanyId();
    return clientRepo.findByIdAndCompanyId(clientId, companyId)
        .orElseThrow(() -> new NotFoundAppException("Client not found"));
  }

  private Project findProjectWithinTenant(Long id, UserPrincipal up) {
    if (isSuperAdmin(up)) {
      return projectRepo.findById(id).orElseThrow(() -> new NotFoundAppException("Project not found"));
    }
    return projectRepo.findByIdAndCompanyId(id, requireTenantCompanyId())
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
