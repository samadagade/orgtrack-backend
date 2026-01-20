package com.example.bms.service;

import com.example.bms.dto.company.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CompanyService {
  CompanyResponse create(CompanyCreateRequest req);
  CompanyResponse getById(Long id);
  Page<CompanyResponse> list(Pageable pageable);
  CompanyResponse update(Long id, CompanyUpdateRequest req);
  void delete(Long id);
}
