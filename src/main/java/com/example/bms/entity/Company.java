package com.example.bms.entity;

import com.example.bms.entity.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "companies")
@SQLDelete(sql = "UPDATE companies SET active=false WHERE id=?")
@Where(clause = "active=true")
public class Company extends AuditableEntity {

  @Column(nullable = false, unique = true, length = 120)
  private String name;
}
