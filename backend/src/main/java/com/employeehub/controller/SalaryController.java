package com.employeehub.controller;

import com.employeehub.dto.Dtos.SalaryResponse;
import com.employeehub.service.SalaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/salaries")
@RequiredArgsConstructor
public class SalaryController {

    private final SalaryService service;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<SalaryResponse> list(@RequestParam int month, @RequestParam int year) {
        return service.list(month, year);
    }

    @PostMapping("/calculate")
    @PreAuthorize("hasRole('ADMIN')")
    public List<SalaryResponse> calculate(@RequestParam int month, @RequestParam int year) {
        return service.calculate(month, year);
    }

    @GetMapping("/mine")
    public List<SalaryResponse> mine() {
        return service.mine();
    }
}
