package com.example.bms.mapper;

import com.example.bms.dto.project.ProjectResponse;
import com.example.bms.entity.Project;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProjectMapper {
  ProjectResponse toResponse(Project entity);
}
