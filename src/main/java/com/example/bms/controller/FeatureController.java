package com.example.bms.controller;

import com.example.bms.dto.feature.*;
import com.example.bms.service.FeatureService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/features")
@RequiredArgsConstructor
public class FeatureController {

  private final FeatureService service;

  @Operation(summary = "Create feature under a project (COMPANY_ADMIN or SUPER_ADMIN). Triggers project totalCost recalculation.")
  @PostMapping
  public FeatureResponse create(@Valid @RequestBody FeatureCreateRequest req) {
    return service.create(req);
  }

  @Operation(summary = "Get feature by id (tenant-isolated)")
  @GetMapping("/{id}")
  public FeatureResponse get(@PathVariable Long id) {
    return service.getById(id);
  }

  @Operation(summary = "List features (tenant-isolated). Optional filter: projectId")
  @GetMapping
  public Page<FeatureResponse> list(
      @RequestParam(required = false) Long projectId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(defaultValue = "id,desc") String sort
  ) {
    Sort s = Sort.by(sort.split(",")[0]).descending();
    if (sort.endsWith(",asc")) s = Sort.by(sort.split(",")[0]).ascending();
    Pageable pageable = PageRequest.of(page, size, s);
    return service.list(projectId, pageable);
  }

  @Operation(summary = "Update feature (COMPANY_ADMIN or SUPER_ADMIN). Triggers project totalCost recalculation.")
  @PutMapping("/{id}")
  public FeatureResponse update(@PathVariable Long id, @Valid @RequestBody FeatureUpdateRequest req) {
    return service.update(id, req);
  }

  @Operation(summary = "Soft delete feature (COMPANY_ADMIN or SUPER_ADMIN). Triggers project totalCost recalculation.")
  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    service.delete(id);
  }
}
