package com.example.bms.config;

import com.example.bms.entity.UserAccount;
import com.example.bms.entity.enums.Role;
import com.example.bms.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class SeedDataConfig {

  @Bean
  CommandLineRunner seed(UserAccountRepository userRepo, PasswordEncoder encoder) {
    return args -> {
      if (userRepo.existsByUsername("superadmin")) return;

      UserAccount u = UserAccount.builder()
          .username("superadmin")
          .passwordHash(encoder.encode("superadmin123"))
          .role(Role.SUPER_ADMIN)
          .companyId(null)
          // .active(true)
          .build();

      userRepo.save(u);
    };
  }
}
