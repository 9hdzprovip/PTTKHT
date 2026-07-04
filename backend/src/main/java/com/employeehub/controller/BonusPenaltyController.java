package com.employeehub.controller;

import com.employeehub.dto.Dtos.*;
import com.employeehub.service.BonusPenaltyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bonus-penalties")
@RequiredArgsConstructor
public class BonusPenaltyController {

    private final BonusPenaltyService service;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<BonusPenaltyResponse> list(@RequestParam int month, @RequestParam int year) {
        return service.list(month, year);
    }

    @GetMapping("/mine")
    public List<BonusPenaltyResponse> mine() {
        return service.mine();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public BonusPenaltyResponse create(@Valid @RequestBody BonusPenaltyRequest r) {
        return service.create(r);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public BonusPenaltyResponse update(@PathVariable Long id, @Valid @RequestBody BonusPenaltyRequest r) {
        return service.update(id, r);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiMessage delete(@PathVariable Long id) {
        service.delete(id);
        return new ApiMessage("Đã xóa thưởng/phạt");
    }
}
