package com.example.bms.controller;

import com.example.bms.dto.client.*;
import com.example.bms.service.ClientService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {

  private final ClientService service;

  @Operation(summary = "Create client (COMPANY_ADMIN or SUPER_ADMIN)")
  @PostMapping
  public ClientResponse create(@Valid @RequestBody ClientCreateRequest req) {
    return service.create(req);
  }

  @Operation(summary = "Get client by id (tenant-isolated)")
  @GetMapping("/{id}")
  public ClientResponse get(@PathVariable Long id) {
    return service.getById(id);
  }

  @Operation(summary = "List clients for a company (tenant-isolated; SUPER_ADMIN requires companyId)")
  @GetMapping
  public Page<ClientResponse> list(
      @RequestParam(required = false) Long companyId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(defaultValue = "id,desc") String sort
  ) {
    Sort s = Sort.by(sort.split(",")[0]).descending();
    if (sort.endsWith(",asc")) s = Sort.by(sort.split(",")[0]).ascending();
    Pageable pageable = PageRequest.of(page, size, s);
    return service.list(companyId, pageable);
  }

  @Operation(summary = "Update client (COMPANY_ADMIN or SUPER_ADMIN)")
  @PutMapping("/{id}")
  public ClientResponse update(@PathVariable Long id, @Valid @RequestBody ClientUpdateRequest req) {
    return service.update(id, req);
  }

  @Operation(summary = "Soft delete client (COMPANY_ADMIN or SUPER_ADMIN)")
  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    service.delete(id);
  }  
}
