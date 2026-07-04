package com.employeehub.service;

import com.employeehub.dto.Dtos.*;
import com.employeehub.entity.UserAccount;
import com.employeehub.exception.BusinessException;
import com.employeehub.exception.ResourceNotFoundException;
import com.employeehub.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final UserAccountRepository repo;
    private final EmployeeService employees;
    private final PasswordEncoder passwordEncoder;

    public List<AccountResponse> list() {
        return repo.findAll().stream()
            .sorted((a, b) -> a.getUsername().compareToIgnoreCase(b.getUsername()))
            .map(AppMapper::account)
            .toList();
    }

    public AccountResponse get(Long id) {
        return AppMapper.account(entity(id));
    }

    @Transactional
    public AccountResponse create(AccountRequest r) {
        if (r.password() == null || r.password().isBlank() || r.password().length() < 6) {
            throw new BusinessException("Mật khẩu phải có ít nhất 6 ký tự");
        }
        validateUnique(null, r);
        validateEmployeeLink(null, r.employeeId());
        UserAccount a = UserAccount.builder()
            .username(r.username().trim())
            .email(r.email().trim().toLowerCase())
            .password(passwordEncoder.encode(r.password()))
            .role(r.role())
            .employee(r.employeeId() == null ? null : employees.entity(r.employeeId()))
            .enabled(r.enabled() == null || r.enabled())
            .build();
        a = repo.save(a);
        return AppMapper.account(a);
    }

    @Transactional
    public AccountResponse update(Long id, AccountRequest r) {
        UserAccount a = entity(id);
        validateUnique(id, r);
        validateEmployeeLink(id, r.employeeId());
        a.setUsername(r.username().trim());
        a.setEmail(r.email().trim().toLowerCase());
        a.setRole(r.role());
        a.setEmployee(r.employeeId() == null ? null : employees.entity(r.employeeId()));
        if (r.enabled() != null) {
            a.setEnabled(r.enabled());
        }
        if (r.password() != null && !r.password().isBlank()) {
            a.setPassword(passwordEncoder.encode(r.password()));
        }
        a = repo.save(a);
        return AppMapper.account(a);
    }

    @Transactional
    public void resetPassword(Long id, PasswordRequest r) {
        UserAccount a = entity(id);
        a.setPassword(passwordEncoder.encode(r.password()));
        repo.save(a);
    }

    @Transactional
    public void delete(Long id) {
        UserAccount a = entity(id);
        if ("admin".equalsIgnoreCase(a.getUsername())) {
            throw new BusinessException("Không thể xóa tài khoản admin mặc định");
        }
        repo.delete(a);
    }

    public UserAccount entity(Long id) {
        return repo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản"));
    }

    private void validateUnique(Long id, AccountRequest r) {
        repo.findByUsernameIgnoreCase(r.username().trim())
            .filter(x -> !x.getId().equals(id))
            .ifPresent(x -> {
                throw new BusinessException("Tên đăng nhập đã tồn tại");
            });
        repo.findByEmailIgnoreCase(r.email().trim())
            .filter(x -> !x.getId().equals(id))
            .ifPresent(x -> {
                throw new BusinessException("Email tài khoản đã tồn tại");
            });
    }

    private void validateEmployeeLink(Long accountId, Long employeeId) {
        if (employeeId == null) return;
        repo.findByEmployeeId(employeeId)
            .filter(x -> !x.getId().equals(accountId))
            .ifPresent(x -> {
                throw new BusinessException("Nhân viên đã được liên kết với tài khoản khác");
            });
    }
}
