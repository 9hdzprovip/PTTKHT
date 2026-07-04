package com.employeehub.service;

import com.employeehub.dto.Dtos.*;
import com.employeehub.entity.*;
import com.employeehub.exception.ResourceNotFoundException;
import com.employeehub.repository.BonusPenaltyRepository;
import com.employeehub.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BonusPenaltyService {

    private final BonusPenaltyRepository repo;
    private final EmployeeService employees;
    private final CurrentUserService currentUser;

    public List<BonusPenaltyResponse> list(int month, int year) {
        return repo.findByMonthAndYearOrderByCreatedAtDesc(month, year).stream()
            .map(AppMapper::bonus)
            .toList();
    }

    public List<BonusPenaltyResponse> mine() {
        UserAccount u = currentUser.get();
        if (u.getEmployee() == null) {
            return List.of();
        }
        return repo.findByEmployeeIdOrderByYearDescMonthDesc(u.getEmployee().getId()).stream()
            .map(AppMapper::bonus)
            .toList();
    }

    @Transactional
    public BonusPenaltyResponse create(BonusPenaltyRequest r) {
        Employee e = employees.entity(r.employeeId());
        BonusPenalty x = BonusPenalty.builder()
            .employee(e)
            .month(r.month())
            .year(r.year())
            .type(r.type())
            .amount(r.amount())
            .reason(r.reason().trim())
            .build();
        x = repo.save(x);
        return AppMapper.bonus(x);
    }

    @Transactional
    public BonusPenaltyResponse update(Long id, BonusPenaltyRequest r) {
        BonusPenalty x = entity(id);
        Employee e = employees.entity(r.employeeId());
        x.setEmployee(e);
        x.setMonth(r.month());
        x.setYear(r.year());
        x.setType(r.type());
        x.setAmount(r.amount());
        x.setReason(r.reason().trim());
        x = repo.save(x);
        return AppMapper.bonus(x);
    }

    @Transactional
    public void delete(Long id) {
        BonusPenalty x = entity(id);
        repo.delete(x);
    }

    private BonusPenalty entity(Long id) {
        return repo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khoản thưởng/phạt"));
    }
}
