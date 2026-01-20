package com.example.bms.repository;

import com.example.bms.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {
  Page<Project> findAllByCompanyId(Long companyId, Pageable pageable);
  Page<Project> findAllByCompanyIdAndClientId(Long companyId, Long clientId, Pageable pageable);
  Page<Project> findAllByClientId(Long clientId, Pageable pageable);

  Optional<Project> findByIdAndCompanyId(Long id, Long companyId);
  Optional<Project> findByIdAndCompanyIdAndClientId(Long id, Long companyId, Long clientId);
}
