package com.example.bms.mapper;

import com.example.bms.dto.company.CompanyResponse;
import com.example.bms.entity.Company;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CompanyMapper {
  CompanyResponse toResponse(Company entity);
}
