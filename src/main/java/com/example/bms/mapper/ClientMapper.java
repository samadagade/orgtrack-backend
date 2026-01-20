package com.example.bms.mapper;

import com.example.bms.dto.client.ClientResponse;
import com.example.bms.entity.Client;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ClientMapper {
  ClientResponse toResponse(Client entity);
}
