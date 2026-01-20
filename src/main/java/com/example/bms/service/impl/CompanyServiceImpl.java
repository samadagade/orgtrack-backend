package com.example.bms.service.impl;

import com.example.bms.dto.company.*;
import com.example.bms.entity.Company;
import com.example.bms.exception.BadRequestAppException;
import com.example.bms.exception.NotFoundAppException;
import com.example.bms.exception.AccessDeniedAppException;
import com.example.bms.mapper.CompanyMapper;
import com.example.bms.repository.CompanyRepository;
import com.example.bms.security.UserPrincipal;
import com.example.bms.service.CompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CompanyServiceImpl implements CompanyService {

  private final CompanyRepository companyRepo;
  private final CompanyMapper mapper;

  @Override
  public CompanyResponse create(CompanyCreateRequest req) {
    requireSuperAdmin();
    if (companyRepo.existsByNameIgnoreCase(req.name())) {
      throw new BadRequestAppException("Company name already exists");
    }
    Company c = Company.builder().name(req.name()).build();
    return mapper.toResponse(companyRepo.save(c));
  }

  @Override
  @Transactional(readOnly = true)
  public CompanyResponse getById(Long id) {
    requireSuperAdmin();
    Company c = companyRepo.findById(id).orElseThrow(() -> new NotFoundAppException("Company not found"));
    return mapper.toResponse(c);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<CompanyResponse> list(Pageable pageable) {
    requireSuperAdmin();
    return companyRepo.findAll(pageable).map(mapper::toResponse);
  }

  @Override
  public CompanyResponse update(Long id, CompanyUpdateRequest req) {
    requireSuperAdmin();
    Company c = companyRepo.findById(id).orElseThrow(() -> new NotFoundAppException("Company not found"));
    c.setName(req.name());
    return mapper.toResponse(companyRepo.save(c));
  }

  @Override
  public void delete(Long id) {
    requireSuperAdmin();
    Company c = companyRepo.findById(id).orElseThrow(() -> new NotFoundAppException("Company not found"));
    companyRepo.delete(c);
  }

  private void requireSuperAdmin() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal up)) {
      throw new AccessDeniedAppException("Unauthorized");
    }
    if (!up.getRole().name().equals("SUPER_ADMIN")) {
      throw new AccessDeniedAppException("Only SUPER_ADMIN can manage companies");
    }
  }
}
