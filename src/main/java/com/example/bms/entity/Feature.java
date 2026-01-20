package com.example.bms.entity;

import com.example.bms.entity.base.AuditableEntity;
import com.example.bms.entity.enums.PricingType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "features",
    indexes = {
        @Index(name = "idx_features_company_id", columnList = "company_id"),
        @Index(name = "idx_features_project_id", columnList = "project_id")
    })
@SQLDelete(sql = "UPDATE features SET active=false WHERE id=?")
@Where(clause = "active=true")
public class Feature extends AuditableEntity {

  @Column(nullable = false, length = 180)
  private String name;

  @Column(name = "company_id", nullable = false)
  private Long companyId;

  @Column(name = "project_id", nullable = false)
  private Long projectId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "project_id", referencedColumnName = "id", insertable = false, updatable = false)
  private Project project;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 16)
  private PricingType pricingType;

  @Column(precision = 19, scale = 2)
  private BigDecimal fixedPrice;

  @Column(precision = 19, scale = 2)
  private BigDecimal hourlyRate;

  @Column(precision = 19, scale = 2)
  private BigDecimal hours;
}
