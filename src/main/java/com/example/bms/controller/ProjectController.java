package com.example.bms.controller;

import com.example.bms.dto.project.*;
import com.example.bms.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

  private final ProjectService service;

  @Operation(summary = "Create project under a client (COMPANY_ADMIN or SUPER_ADMIN)")
  @PostMapping
  public ProjectResponse create(@Valid @RequestBody ProjectCreateRequest req) {
    return service.create(req);
  }

  @Operation(summary = "Get project by id (tenant-isolated)")
  @GetMapping("/{id}")
  public ProjectResponse get(@PathVariable Long id) {
    return service.getById(id);
  }

  @Operation(summary = "List projects (tenant-isolated). Optional filter: clientId")
  @GetMapping
  public Page<ProjectResponse> list(
      @RequestParam(required = false) Long clientId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(defaultValue = "id,desc") String sort
  ) {
    Sort s = Sort.by(sort.split(",")[0]).descending();
    if (sort.endsWith(",asc")) s = Sort.by(sort.split(",")[0]).ascending();
    Pageable pageable = PageRequest.of(page, size, s);
    return service.list(clientId, pageable);
  }

  @Operation(summary = "Update project name (COMPANY_ADMIN or SUPER_ADMIN)")
  @PutMapping("/{id}")
  public ProjectResponse update(@PathVariable Long id, @Valid @RequestBody ProjectUpdateRequest req) {
    return service.update(id, req);
  }

  @Operation(summary = "Update project status with lifecycle enforcement (DRAFT→ACTIVE→COMPLETED→ARCHIVED)")
  @PatchMapping("/{id}/status")
  public ProjectResponse updateStatus(@PathVariable Long id, @Valid @RequestBody ProjectStatusUpdateRequest req) {
    return service.updateStatus(id, req);
  }

  @Operation(summary = "Soft delete project (COMPANY_ADMIN or SUPER_ADMIN)")
  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    service.delete(id);
  }
}
