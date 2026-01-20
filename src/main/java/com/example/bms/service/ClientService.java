package com.example.bms.service;

import com.example.bms.dto.client.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClientService {
  ClientResponse create(ClientCreateRequest req);
  ClientResponse getById(Long id);
  Page<ClientResponse> list(Long companyId, Pageable pageable);
  ClientResponse update(Long id, ClientUpdateRequest req);
  void delete(Long id);
}
