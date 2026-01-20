package com.example.bms.repository;

import com.example.bms.entity.Feature;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FeatureRepository extends JpaRepository<Feature, Long> {
  Page<Feature> findAllByCompanyId(Long companyId, Pageable pageable);
  Page<Feature> findAllByCompanyIdAndProjectId(Long companyId, Long projectId, Pageable pageable);
  Page<Feature> findAllByProjectId(Long projectId, Pageable pageable);

  Optional<Feature> findByIdAndCompanyId(Long id, Long companyId);

  List<Feature> findAllByCompanyIdAndProjectId(Long companyId, Long projectId);
}
