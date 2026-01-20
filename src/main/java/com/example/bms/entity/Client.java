package com.example.bms.entity;

import com.example.bms.entity.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "clients",
    indexes = {
        @Index(name = "idx_clients_company_id", columnList = "company_id")
    })
@SQLDelete(sql = "UPDATE clients SET active=false WHERE id=?")
@Where(clause = "active=true")
public class Client extends AuditableEntity {

  @Column(nullable = false, length = 120)
  private String name;

  @Column(name = "company_id", nullable = false)
  private Long companyId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "company_id", referencedColumnName = "id", insertable = false, updatable = false)
  private Company company;
}
