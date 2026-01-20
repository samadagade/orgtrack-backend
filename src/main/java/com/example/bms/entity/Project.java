package com.example.bms.entity;

import com.example.bms.entity.base.AuditableEntity;
import com.example.bms.entity.enums.ProjectStatus;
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
@Table(name = "projects",
    indexes = {
        @Index(name = "idx_projects_company_id", columnList = "company_id"),
        @Index(name = "idx_projects_client_id", columnList = "client_id")
    })
@SQLDelete(sql = "UPDATE projects SET active=false WHERE id=?")
@Where(clause = "active=true")
public class Project extends AuditableEntity {

  @Column(nullable = false, length = 160)
  private String name;

  @Column(name = "company_id", nullable = false)
  private Long companyId;

  @Column(name = "client_id", nullable = false)
  private Long clientId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "client_id", referencedColumnName = "id", insertable = false, updatable = false)
  private Client client;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 24)
  private ProjectStatus status;

  @Column(nullable = false, precision = 19, scale = 2)
  private BigDecimal totalCost;
}
