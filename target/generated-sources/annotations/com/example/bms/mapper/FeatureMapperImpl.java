package com.example.bms.mapper;

import com.example.bms.dto.feature.FeatureResponse;
import com.example.bms.entity.Feature;
import com.example.bms.entity.enums.PricingType;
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
public class FeatureMapperImpl implements FeatureMapper {

    @Override
    public FeatureResponse toResponse(Feature entity) {
        if ( entity == null ) {
            return null;
        }

        Long id = null;
        String name = null;
        Long companyId = null;
        Long projectId = null;
        PricingType pricingType = null;
        BigDecimal fixedPrice = null;
        BigDecimal hourlyRate = null;
        BigDecimal hours = null;
        Instant createdAt = null;
        Instant updatedAt = null;

        id = entity.getId();
        name = entity.getName();
        companyId = entity.getCompanyId();
        projectId = entity.getProjectId();
        pricingType = entity.getPricingType();
        fixedPrice = entity.getFixedPrice();
        hourlyRate = entity.getHourlyRate();
        hours = entity.getHours();
        createdAt = entity.getCreatedAt();
        updatedAt = entity.getUpdatedAt();

        FeatureResponse featureResponse = new FeatureResponse( id, name, companyId, projectId, pricingType, fixedPrice, hourlyRate, hours, createdAt, updatedAt );

        return featureResponse;
    }
}
