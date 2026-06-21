package com.employeehub.service;

import com.employeehub.dto.Dtos.*;
import com.employeehub.entity.*;
import com.employeehub.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class DashboardService {
    private final EmployeeRepository employees; private final LeaveRequestRepository leaves; private final SalaryMonthlyRepository salaries;
    private final AttendanceMonthlyRepository attendance; private final BonusPenaltyRepository bonusPenalties; private final DepartmentRepository departments;
    public DashboardResponse get(int month,int year){
        List<Employee> emps=employees.findAll(); List<SalaryMonthly> sal=salaries.findByMonthAndYearOrderByFinalSalaryDesc(month,year); List<AttendanceMonthly> att=attendance.findByMonthAndYearOrderByEmployeeEmployeeCodeAsc(month,year); List<BonusPenalty> bp=bonusPenalties.findByMonthAndYearOrderByCreatedAtDesc(month,year);
        BigDecimal totalSalary=sal.stream().map(SalaryMonthly::getFinalSalary).reduce(BigDecimal.ZERO,BigDecimal::add);
        long absent=att.stream().filter(a->a.getAbsentDays()>0).count();
        BigDecimal bonus=bp.stream().filter(x->x.getType()==BonusType.BONUS).map(BonusPenalty::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);
        BigDecimal penalty=bp.stream().filter(x->x.getType()==BonusType.PENALTY).map(BonusPenalty::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);
        List<RankingItem> topSalary=sal.stream().limit(5).map(x->new RankingItem(x.getEmployee().getFullName(),x.getFinalSalary())).toList();
        List<RankingItem> topOt=att.stream().filter(x->x.getOvertimeHours().compareTo(BigDecimal.ZERO)>0).sorted(Comparator.comparing(AttendanceMonthly::getOvertimeHours).reversed()).limit(5).map(x->new RankingItem(x.getEmployee().getFullName(),x.getOvertimeHours())).toList();
        Map<String,Long> dist=emps.stream().collect(Collectors.groupingBy(e->e.getDepartment()==null?"Chưa phân":e.getDepartment().getDepartmentName(),LinkedHashMap::new,Collectors.counting()));
        List<DepartmentDistribution> distribution=dist.entrySet().stream().map(x->new DepartmentDistribution(x.getKey(),x.getValue())).toList();
        return new DashboardResponse(emps.size(),leaves.countByStatus(LeaveStatus.PENDING),totalSalary,absent,bonus,penalty,topSalary,topOt,distribution);
    }
}
