package com.employeehub.controller;

import com.employeehub.dto.Dtos.*;
import com.employeehub.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AccountController {

    private final AccountService service;

    @GetMapping
    public List<AccountResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public AccountResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    public AccountResponse create(@Valid @RequestBody AccountRequest r) {
        return service.create(r);
    }

    @PutMapping("/{id}")
    public AccountResponse update(@PathVariable Long id, @Valid @RequestBody AccountRequest r) {
        return service.update(id, r);
    }

    @PatchMapping("/{id}/password")
    public ApiMessage reset(@PathVariable Long id, @Valid @RequestBody PasswordRequest r) {
        service.resetPassword(id, r);
        return new ApiMessage("Đã đặt lại mật khẩu");
    }

    @DeleteMapping("/{id}")
    public ApiMessage delete(@PathVariable Long id) {
        service.delete(id);
        return new ApiMessage("Đã xóa tài khoản");
    }
}
