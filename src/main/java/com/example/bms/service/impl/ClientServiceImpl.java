package com.example.bms.service.impl;

import com.example.bms.dto.client.*;
import com.example.bms.entity.Client;
import com.example.bms.exception.AccessDeniedAppException;
import com.example.bms.exception.BadRequestAppException;
import com.example.bms.exception.NotFoundAppException;
import com.example.bms.mapper.ClientMapper;
import com.example.bms.repository.ClientRepository;
import com.example.bms.security.TenantContext;
import com.example.bms.security.UserPrincipal;
import com.example.bms.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ClientServiceImpl implements ClientService {

  private final ClientRepository clientRepo;
  private final ClientMapper mapper;

  @Override
  public ClientResponse create(ClientCreateRequest req) {
    UserPrincipal up = requireAuth();
    Long tenantCompanyId = up.getCompanyId();

    if (!isSuperAdmin(up) && (tenantCompanyId == null || !tenantCompanyId.equals(req.companyId()))) {
      throw new AccessDeniedAppException("Cannot create client for another company");
    }

    Client client = Client.builder()
        .name(req.name())
        .companyId(req.companyId())
        .build();

    return mapper.toResponse(clientRepo.save(client));
  }

  @Override
  @Transactional(readOnly = true)
  public ClientResponse getById(Long id) {
    UserPrincipal up = requireAuth();
    Client c = isSuperAdmin(up)
        ? clientRepo.findById(id).orElseThrow(() -> new NotFoundAppException("Client not found"))
        : clientRepo.findByIdAndCompanyId(id, requireTenantCompanyId())
            .orElseThrow(() -> new NotFoundAppException("Client not found"));
    return mapper.toResponse(c);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<ClientResponse> list(Long companyId, Pageable pageable) {
    UserPrincipal up = requireAuth();
    if (isSuperAdmin(up)) {
      if (companyId == null) throw new BadRequestAppException("companyId is required");
      return clientRepo.findAllByCompanyId(companyId, pageable).map(mapper::toResponse);
    }
    return clientRepo.findAllByCompanyId(requireTenantCompanyId(), pageable).map(mapper::toResponse);
  }

  @Override
  public ClientResponse update(Long id, ClientUpdateRequest req) {
    UserPrincipal up = requireAuth();
    if (up.getRole().name().equals("CLIENT_USER")) {
      throw new AccessDeniedAppException("CLIENT_USER has read-only access");
    }

    Client c = isSuperAdmin(up)
        ? clientRepo.findById(id).orElseThrow(() -> new NotFoundAppException("Client not found"))
        : clientRepo.findByIdAndCompanyId(id, requireTenantCompanyId())
            .orElseThrow(() -> new NotFoundAppException("Client not found"));

    c.setName(req.name());
    return mapper.toResponse(clientRepo.save(c));
  }

  @Override
  public void delete(Long id) {
    UserPrincipal up = requireAuth();
    if (up.getRole().name().equals("CLIENT_USER")) {
      throw new AccessDeniedAppException("CLIENT_USER has read-only access");
    }

    Client c = isSuperAdmin(up)
        ? clientRepo.findById(id).orElseThrow(() -> new NotFoundAppException("Client not found"))
        : clientRepo.findByIdAndCompanyId(id, requireTenantCompanyId())
            .orElseThrow(() -> new NotFoundAppException("Client not found"));

    clientRepo.delete(c);
  }

  private Long requireTenantCompanyId() {
    Long cid = TenantContext.getCompanyId();
    if (cid == null) throw new AccessDeniedAppException("Tenant companyId missing");
    return cid;
  }

  private boolean isSuperAdmin(UserPrincipal up) {
    return up.getRole().name().equals("SUPER_ADMIN");
  }

  private UserPrincipal requireAuth() {
    Object p = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    if (!(p instanceof UserPrincipal up)) throw new AccessDeniedAppException("Unauthorized");
    return up;
  }
}
