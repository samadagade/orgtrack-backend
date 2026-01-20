package com.example.bms.mapper;

import com.example.bms.dto.client.ClientResponse;
import com.example.bms.entity.Client;
import java.time.Instant;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-15T18:24:01+0530",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.45.0.v20260101-2150, environment: Java 21.0.9 (Eclipse Adoptium)"
)
@Component
public class ClientMapperImpl implements ClientMapper {

    @Override
    public ClientResponse toResponse(Client entity) {
        if ( entity == null ) {
            return null;
        }

        Long id = null;
        String name = null;
        Long companyId = null;
        Instant createdAt = null;
        Instant updatedAt = null;

        id = entity.getId();
        name = entity.getName();
        companyId = entity.getCompanyId();
        createdAt = entity.getCreatedAt();
        updatedAt = entity.getUpdatedAt();

        ClientResponse clientResponse = new ClientResponse( id, name, companyId, createdAt, updatedAt );

        return clientResponse;
    }
}
