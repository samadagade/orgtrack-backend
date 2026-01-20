package com.example.bms.repository;

import com.example.bms.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, Long> {
  boolean existsByNameIgnoreCase(String name);
}
