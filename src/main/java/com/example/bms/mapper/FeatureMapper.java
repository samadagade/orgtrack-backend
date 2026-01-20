package com.example.bms.mapper;

import com.example.bms.dto.feature.FeatureResponse;
import com.example.bms.entity.Feature;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FeatureMapper {
  FeatureResponse toResponse(Feature entity);
}
