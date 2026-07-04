package com.employeehub.controller;

import com.employeehub.dto.Dtos.DashboardResponse;
import com.employeehub.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class DashboardController {

    private final DashboardService service;

    @GetMapping
    public DashboardResponse get(@RequestParam int month, @RequestParam int year) {
        return service.get(month, year);
    }
}
