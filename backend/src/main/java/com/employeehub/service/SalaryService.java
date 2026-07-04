package com.employeehub.service;

import com.employeehub.dto.Dtos.*;
import com.employeehub.entity.*;
import com.employeehub.exception.BusinessException;
import com.employeehub.repository.*;
import com.employeehub.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SalaryService {

    private final SalaryMonthlyRepository repo;
    private final AttendanceMonthlyRepository attendance;
    private final BonusPenaltyRepository bonusPenalty;
    private final CurrentUserService currentUser;

    public List<SalaryResponse> list(int month, int year) {
        return repo.findByMonthAndYearOrderByFinalSalaryDesc(month, year).stream()
            .map(AppMapper::salary)
            .toList();
    }

    public List<SalaryResponse> mine() {
        UserAccount u = currentUser.get();
        if (u.getEmployee() == null) {
            return List.of();
        }
        return repo.findByEmployeeIdOrderByYearDescMonthDesc(u.getEmployee().getId()).stream()
            .map(AppMapper::salary)
            .toList();
    }

    @Transactional
    public List<SalaryResponse> calculate(int month, int year) {
        List<AttendanceMonthly> rows = attendance.findByMonthAndYearOrderByEmployeeEmployeeCodeAsc(month, year);
        if (rows.isEmpty()) {
            throw new BusinessException("Chưa có dữ liệu chấm công tháng " + month + "/" + year);
        }
        for (AttendanceMonthly a : rows) {
            Employee e = a.getEmployee();
            BigDecimal base = nvl(e.getBaseSalary());
            BigDecimal allowance = e.getPosition() == null ? BigDecimal.ZERO : nvl(e.getPosition().getAllowance());
            List<BonusPenalty> extras = bonusPenalty.findByEmployeeIdAndMonthAndYear(e.getId(), month, year);
            BigDecimal bonus = extras.stream()
                .filter(x -> x.getType() == BonusType.BONUS)
                .map(BonusPenalty::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal penalty = extras.stream()
                .filter(x -> x.getType() == BonusType.PENALTY)
                .map(BonusPenalty::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            int standard = Math.max(1, a.getStandardWorkingDays());
            int working = Math.min(Math.max(0, a.getWorkingDays()), standard);
            int leave = Math.max(0, Math.min(a.getLeaveDays(), standard - working));
            int paid = working + leave;
            BigDecimal daily = base.divide(BigDecimal.valueOf(standard), 8, RoundingMode.HALF_UP);
            BigDecimal hourly = daily.divide(BigDecimal.valueOf(8), 8, RoundingMode.HALF_UP);
            BigDecimal workingSalary = daily.multiply(BigDecimal.valueOf(paid)).setScale(0, RoundingMode.HALF_UP);
            BigDecimal overtime = hourly.multiply(nvl(a.getOvertimeHours())).multiply(new BigDecimal("1.5")).setScale(0, RoundingMode.HALF_UP);
            BigDecimal total = workingSalary.add(allowance).add(overtime).add(bonus).subtract(penalty).max(BigDecimal.ZERO).setScale(0, RoundingMode.HALF_UP);

            SalaryMonthly s = repo.findByEmployeeIdAndMonthAndYear(e.getId(), month, year)
                .orElseGet(SalaryMonthly::new);
            s.setEmployee(e);
            s.setMonth(month);
            s.setYear(year);
            s.setBaseSalary(base);
            s.setAllowance(allowance);
            s.setBonusTotal(bonus);
            s.setPenaltyTotal(penalty);
            s.setOvertimeSalary(overtime);
            s.setWorkingSalary(workingSalary);
            s.setFinalSalary(total);
            s.setCalculatedAt(LocalDateTime.now());
            repo.save(s);
        }
        return list(month, year);
    }

    private BigDecimal nvl(BigDecimal x) {
        return x == null ? BigDecimal.ZERO : x;
    }
}
