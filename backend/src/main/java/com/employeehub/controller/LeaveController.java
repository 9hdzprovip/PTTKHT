package com.employeehub.controller;

import com.employeehub.dto.Dtos.*;
import com.employeehub.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService service;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<LeaveResponse> all() {
        return service.all();
    }

    @GetMapping("/mine")
    public List<LeaveResponse> mine() {
        return service.mine();
    }

    @PostMapping("/mine")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public LeaveResponse create(@Valid @RequestBody LeaveCreateRequest r) {
        return service.createMine(r);
    }

    @PatchMapping("/{id}/decision")
    @PreAuthorize("hasRole('ADMIN')")
    public LeaveResponse decide(@PathVariable Long id, @Valid @RequestBody LeaveDecisionRequest r) {
        return service.decide(id, r);
    }

    @DeleteMapping("/mine/{id}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ApiMessage delete(@PathVariable Long id) {
        service.deleteMine(id);
        return new ApiMessage("Đã xóa đơn nghỉ");
    }
}
