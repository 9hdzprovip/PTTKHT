package com.employeehub.security;

import com.employeehub.entity.UserAccount;
import com.employeehub.exception.ResourceNotFoundException;
import com.employeehub.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class CurrentUserService {
    private final UserAccountRepository repository;
    public UserAccount get(){
        String username=SecurityContextHolder.getContext().getAuthentication().getName();
        return repository.findByUsernameIgnoreCase(username).orElseThrow(()->new ResourceNotFoundException("Không tìm thấy tài khoản đăng nhập"));
    }
}
