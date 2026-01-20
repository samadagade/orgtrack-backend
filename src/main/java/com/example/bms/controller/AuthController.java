package com.example.bms.controller;

import com.example.bms.dto.auth.*;
import com.example.bms.entity.UserAccount;
import com.example.bms.exception.AccessDeniedAppException;
import com.example.bms.exception.BadRequestAppException;
import com.example.bms.repository.UserAccountRepository;
import com.example.bms.security.JwtService;
import com.example.bms.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

  private final AuthenticationManager authenticationManager;
  private final JwtService jwtService;
  private final UserAccountRepository userRepo;
  private final PasswordEncoder encoder;

  @PostMapping("/login")
  public AuthResponse login(@Valid @RequestBody AuthRequest req) {
    Authentication auth = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(req.username(), req.password())
    );
    SecurityContextHolder.getContext().setAuthentication(auth);

    UserPrincipal up = (UserPrincipal) auth.getPrincipal();
    String token = jwtService.generateToken(up.getUsername(), up.getRole(), up.getCompanyId());
    return new AuthResponse(token);
  }

  @PostMapping("/register")
  public void register(@Valid @RequestBody RegisterUserRequest req) {
    UserPrincipal requester = requireAuth();
    if (!requester.getRole().name().equals("SUPER_ADMIN")) {
      throw new AccessDeniedAppException("Only SUPER_ADMIN can register users");
    }

    if (userRepo.existsByUsername(req.username())) {
      throw new BadRequestAppException("Username already exists");
    }

    if (req.role().name().equals("SUPER_ADMIN")) {
      throw new BadRequestAppException("Cannot create another SUPER_ADMIN via API");
    }
    if (req.companyId() == null) {
      throw new BadRequestAppException("companyId is required for non-super users");
    }

    UserAccount u = UserAccount.builder()
        .username(req.username())
        .passwordHash(encoder.encode(req.password()))
        .role(req.role())
        .companyId(req.companyId())
        // .active(true)
        .build();

    userRepo.save(u);
  }

  private UserPrincipal requireAuth() {
    Object p = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    if (!(p instanceof UserPrincipal up)) throw new AccessDeniedAppException("Unauthorized");
    return up;
  }
}
