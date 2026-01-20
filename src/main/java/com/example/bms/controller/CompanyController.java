package com.example.bms.controller;

import com.example.bms.dto.company.*;
import com.example.bms.service.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/companies")
@RequiredArgsConstructor
public class CompanyController {

  private final CompanyService service;

  @Operation(summary = "Create company (SUPER_ADMIN only)")
  @PostMapping
  public CompanyResponse create(@Valid @RequestBody CompanyCreateRequest req) {
    return service.create(req);
  }

  @Operation(summary = "Get company by id (SUPER_ADMIN only)")
  @GetMapping("/{id}")
  public CompanyResponse get(@PathVariable Long id) {
    return service.getById(id);
  }

  @Operation(summary = "List companies (SUPER_ADMIN only)")
  @GetMapping
  public Page<CompanyResponse> list(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(defaultValue = "id,desc") String sort
  ) {
    Sort s = Sort.by(sort.split(",")[0]).descending();
    if (sort.endsWith(",asc")) s = Sort.by(sort.split(",")[0]).ascending();
    Pageable pageable = PageRequest.of(page, size, s);
    return service.list(pageable);
  }

  @Operation(summary = "Update company (SUPER_ADMIN only)")
  @PutMapping("/{id}")
  public CompanyResponse update(@PathVariable Long id, @Valid @RequestBody CompanyUpdateRequest req) {
    return service.update(id, req);
  }

  @Operation(summary = "Soft delete company (SUPER_ADMIN only)")
  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    service.delete(id);
  }

  @Operation(summary = "Get company by id (SUPER_ADMIN only)")
  @GetMapping("/by-id")
  public CompanyResponse getByReq(@RequestParam Long id) {
    return service.getById(id);
  }
}
