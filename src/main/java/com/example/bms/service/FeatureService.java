package com.example.bms.service;

import com.example.bms.dto.feature.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FeatureService {
  FeatureResponse create(FeatureCreateRequest req);
  FeatureResponse getById(Long id);
  Page<FeatureResponse> list(Long projectId, Pageable pageable);
  FeatureResponse update(Long id, FeatureUpdateRequest req);
  void delete(Long id);
}
