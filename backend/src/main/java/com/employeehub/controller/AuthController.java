package com.employeehub.controller;

import com.employeehub.dto.Dtos.*;
import com.employeehub.security.CurrentUserService;
import com.employeehub.service.AppMapper;
import com.employeehub.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService auth;
    private final CurrentUserService current;

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest r) {
        return auth.login(r);
    }

    @GetMapping("/me")
    public UserView me() {
        return AppMapper.user(current.get());
    }
}
