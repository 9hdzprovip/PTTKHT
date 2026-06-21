package com.employeehub.security;

import com.employeehub.entity.UserAccount;
import com.employeehub.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserAccountRepository repository;
    @Override public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        UserAccount a=repository.findByUsernameIgnoreCaseOrEmailIgnoreCase(identifier,identifier)
                .orElseThrow(()->new UsernameNotFoundException("Không tìm thấy tài khoản"));
        return User.withUsername(a.getUsername()).password(a.getPassword())
                .authorities("ROLE_"+a.getRole().name()).disabled(!a.isEnabled()).build();
    }
}
