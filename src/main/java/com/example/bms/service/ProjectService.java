package com.example.bms.service;

import com.example.bms.dto.project.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProjectService {
  ProjectResponse create(ProjectCreateRequest req);
  ProjectResponse getById(Long id);
  Page<ProjectResponse> list(Long clientId, Pageable pageable);
  ProjectResponse update(Long id, ProjectUpdateRequest req);
  ProjectResponse updateStatus(Long id, ProjectStatusUpdateRequest req);
  void delete(Long id);
}
