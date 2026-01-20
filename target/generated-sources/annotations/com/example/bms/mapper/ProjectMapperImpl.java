package com.example.bms.mapper;

import com.example.bms.dto.project.ProjectResponse;
import com.example.bms.entity.Project;
import com.example.bms.entity.enums.ProjectStatus;
import java.math.BigDecimal;
import java.time.Instant;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-15T18:24:01+0530",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.45.0.v20260101-2150, environment: Java 21.0.9 (Eclipse Adoptium)"
)
@Component
public class ProjectMapperImpl implements ProjectMapper {

    @Override
    public ProjectResponse toResponse(Project entity) {
        if ( entity == null ) {
            return null;
        }

        Long id = null;
        String name = null;
        Long companyId = null;
        Long clientId = null;
        ProjectStatus status = null;
        BigDecimal totalCost = null;
        Instant createdAt = null;
        Instant updatedAt = null;

        id = entity.getId();
        name = entity.getName();
        companyId = entity.getCompanyId();
        clientId = entity.getClientId();
        status = entity.getStatus();
        totalCost = entity.getTotalCost();
        createdAt = entity.getCreatedAt();
        updatedAt = entity.getUpdatedAt();

        ProjectResponse projectResponse = new ProjectResponse( id, name, companyId, clientId, status, totalCost, createdAt, updatedAt );

        return projectResponse;
    }
}
