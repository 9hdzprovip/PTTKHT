package com.employeehub.service;

import com.employeehub.dto.Dtos.*;
import com.employeehub.entity.UserAccount;
import com.employeehub.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final CurrentUserService currentUser;

    public ProfileResponse get() {
        UserAccount u = currentUser.get();
        return new ProfileResponse(
            AppMapper.user(u),
            u.getEmployee() == null ? null : AppMapper.employee(u.getEmployee())
        );
    }
}
