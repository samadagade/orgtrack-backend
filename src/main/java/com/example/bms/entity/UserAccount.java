package com.example.bms.entity;

import com.example.bms.entity.base.AuditableEntity;
import com.example.bms.entity.enums.Role;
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
@Table(name = "users",
    indexes = {
        @Index(name = "idx_users_username", columnList = "username", unique = true),
        @Index(name = "idx_users_company_id", columnList = "company_id")
    })
@SQLDelete(sql = "UPDATE users SET active=false WHERE id=?")
@Where(clause = "active=true")
public class UserAccount extends AuditableEntity {

  @Column(nullable = false, unique = true, length = 80)
  private String username;

  @Column(nullable = false, length = 200)
  private String passwordHash;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 24)
  private Role role;

  @Column(name = "company_id")
  private Long companyId;
}
