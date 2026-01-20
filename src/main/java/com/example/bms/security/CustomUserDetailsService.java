package com.example.bms.security;

import com.example.bms.entity.UserAccount;
import com.example.bms.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

  private final UserAccountRepository userRepo;

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    UserAccount user = userRepo.findByUsername(username)
        .orElseThrow(() -> new UsernameNotFoundException("User not found"));

    return new UserPrincipal(user.getId(), user.getUsername(), user.getPasswordHash(), user.getRole(), user.getCompanyId());
  }
}
