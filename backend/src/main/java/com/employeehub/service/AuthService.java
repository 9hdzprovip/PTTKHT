package com.employeehub.service;

import com.employeehub.dto.Dtos.*;
import com.employeehub.entity.UserAccount;
import com.employeehub.exception.BusinessException;
import com.employeehub.repository.UserAccountRepository;
import com.employeehub.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Map;

@Service @RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager; private final UserAccountRepository repository; private final JwtService jwtService;
    @Transactional public AuthResponse login(LoginRequest req){
        try{ authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.identifier(),req.password())); }
        catch(AuthenticationException e){ throw new BusinessException("Tên đăng nhập/email hoặc mật khẩu không đúng"); }
        UserAccount a=repository.findByUsernameIgnoreCaseOrEmailIgnoreCase(req.identifier(),req.identifier()).orElseThrow();
        a.setLastLoginAt(LocalDateTime.now()); repository.save(a);
        UserDetails d=org.springframework.security.core.userdetails.User.withUsername(a.getUsername()).password(a.getPassword()).authorities("ROLE_"+a.getRole().name()).build();
        return new AuthResponse(jwtService.generateToken(d, Map.of("role",a.getRole().name(),"userId",a.getId())),AppMapper.user(a));
    }
}
