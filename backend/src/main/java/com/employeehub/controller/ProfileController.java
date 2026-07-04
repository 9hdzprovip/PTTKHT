package com.employeehub.controller;

import com.employeehub.dto.Dtos.*;
import com.employeehub.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService service;

    @GetMapping
    public ProfileResponse get() {
        return service.get();
    }
}
