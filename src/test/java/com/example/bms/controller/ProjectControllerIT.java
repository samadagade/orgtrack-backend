package com.example.bms.controller;

import com.example.bms.entity.UserAccount;
import com.example.bms.entity.enums.Role;
import com.example.bms.repository.UserAccountRepository;
import com.example.bms.security.JwtService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProjectControllerIT {

  @Autowired MockMvc mockMvc;
  @Autowired UserAccountRepository userRepo;
  @Autowired PasswordEncoder encoder;
  @Autowired JwtService jwtService;

  private String token;

  @BeforeEach
  void setup() {
    userRepo.deleteAll();

    UserAccount admin = UserAccount.builder()
        .username("admin2")
        .passwordHash(encoder.encode("password123"))
        .role(Role.COMPANY_ADMIN)
        .companyId(1L)
        // .active(true)
        .build();
    userRepo.save(admin);

    token = jwtService.generateToken("admin2", Role.COMPANY_ADMIN, 1L);
  }

  @Test
  void projectsList_requiresAuth() throws Exception {
    mockMvc.perform(get("/projects"))
        .andExpect(status().isForbidden());
  }

  @Test
  void projectsList_withToken_ok() throws Exception {
    mockMvc.perform(get("/projects").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk());
  }
}
