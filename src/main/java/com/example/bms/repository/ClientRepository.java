package com.example.bms.repository;

import com.example.bms.entity.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
  Page<Client> findAllByCompanyId(Long companyId, Pageable pageable);
  Optional<Client> findByIdAndCompanyId(Long id, Long companyId);
}
