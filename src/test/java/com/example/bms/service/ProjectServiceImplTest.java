package com.example.bms.service;

import com.example.bms.entity.Feature;
import com.example.bms.entity.Project;
import com.example.bms.entity.enums.PricingType;
import com.example.bms.repository.FeatureRepository;
import com.example.bms.repository.ProjectRepository;
import com.example.bms.service.impl.FeatureServiceImpl;
import com.example.bms.mapper.FeatureMapper;
import org.junit.jupiter.api.*;
import org.mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjectServiceImplTest {

  @Mock private FeatureRepository featureRepo;
  @Mock private ProjectRepository projectRepo;
  @Mock private FeatureMapper featureMapper;

  @InjectMocks private FeatureServiceImpl featureService;

  @BeforeEach
  void init() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void recalcProjectTotal_shouldSumFixedAndHourly() throws Exception {
    Long companyId = 10L;
    Long projectId = 20L;

    Feature f1 = Feature.builder()
        .companyId(companyId).projectId(projectId)
        .pricingType(PricingType.FIXED)
        .fixedPrice(new BigDecimal("100.00"))
        .build();

    Feature f2 = Feature.builder()
        .companyId(companyId).projectId(projectId)
        .pricingType(PricingType.HOURLY)
        .hourlyRate(new BigDecimal("50.00"))
        .hours(new BigDecimal("3"))
        .build();

    when(featureRepo.findAllByCompanyIdAndProjectId(companyId, projectId)).thenReturn(List.of(f1, f2));

    Project p = new Project();
    p.setId(projectId);
    p.setCompanyId(companyId);
    p.setTotalCost(BigDecimal.ZERO);

    when(projectRepo.findByIdAndCompanyId(projectId, companyId)).thenReturn(Optional.of(p));
    when(projectRepo.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

    var m = FeatureServiceImpl.class.getDeclaredMethod("recalcProjectTotal", Long.class, Long.class);
    m.setAccessible(true);
    m.invoke(featureService, projectId, companyId);

    assertEquals(new BigDecimal("250.00"), p.getTotalCost());
    verify(projectRepo).save(p);
  }

  @Test
  void recalcProjectTotal_shouldThrowIfProjectMissing() throws Exception {
    Long companyId = 10L;
    Long projectId = 20L;

    when(featureRepo.findAllByCompanyIdAndProjectId(companyId, projectId)).thenReturn(List.of());
    when(projectRepo.findByIdAndCompanyId(projectId, companyId)).thenReturn(Optional.empty());

    var m = FeatureServiceImpl.class.getDeclaredMethod("recalcProjectTotal", Long.class, Long.class);
    m.setAccessible(true);

    assertThrows(Exception.class, () -> m.invoke(featureService, projectId, companyId));
  }
}
