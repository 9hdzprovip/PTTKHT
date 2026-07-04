package com.employeehub.service;

import com.employeehub.dto.Dtos.*;
import com.employeehub.entity.*;

public final class AppMapper {

    private AppMapper() {}

    public static DepartmentResponse department(Department x) {
        return new DepartmentResponse(
            x.getId(),
            x.getDepartmentName(),
            x.getDescription(),
            x.getCreatedAt()
        );
    }

    public static PositionResponse position(Position x) {
        return new PositionResponse(
            x.getId(),
            x.getPositionName(),
            x.getAllowance(),
            x.getSalaryCoefficient(),
            x.getCreatedAt()
        );
    }

    public static EmployeeResponse employee(Employee x) {
        Department d = x.getDepartment();
        Position p = x.getPosition();
        return new EmployeeResponse(
            x.getId(),
            x.getEmployeeCode(),
            x.getFullName(),
            x.getGender(),
            x.getBirthDate(),
            x.getPhone(),
            x.getEmail(),
            d == null ? null : d.getId(),
            d == null ? null : d.getDepartmentName(),
            p == null ? null : p.getId(),
            p == null ? null : p.getPositionName(),
            p == null ? null : p.getAllowance(),
            p == null ? null : p.getSalaryCoefficient(),
            x.getBaseSalary(),
            x.getHireDate(),
            x.getStatus(),
            x.getCreatedAt()
        );
    }

    public static AccountResponse account(UserAccount x) {
        Employee e = x.getEmployee();
        return new AccountResponse(
            x.getId(),
            x.getUsername(),
            x.getEmail(),
            x.getRole(),
            e == null ? null : e.getId(),
            e == null ? null : e.getFullName(),
            x.isEnabled(),
            x.getLastLoginAt(),
            x.getCreatedAt()
        );
    }

    public static UserView user(UserAccount x) {
        Employee e = x.getEmployee();
        return new UserView(
            x.getId(),
            x.getUsername(),
            x.getEmail(),
            x.getRole(),
            e == null ? null : e.getId(),
            e == null ? null : e.getFullName(),
            x.isEnabled(),
            x.getLastLoginAt()
        );
    }

    public static LeaveResponse leave(LeaveRequest x) {
        Employee e = x.getEmployee();
        return new LeaveResponse(
            x.getId(),
            e.getId(),
            e.getEmployeeCode(),
            e.getFullName(),
            x.getStartDate(),
            x.getEndDate(),
            x.getLeaveType(),
            x.getReason(),
            x.getStatus(),
            x.getApprovedBy() == null ? null : x.getApprovedBy().getUsername(),
            x.getApprovedAt(),
            x.getCreatedAt()
        );
    }

    public static AttendanceResponse attendance(AttendanceMonthly x) {
        Employee e = x.getEmployee();
        return new AttendanceResponse(
            x.getId(),
            e.getId(),
            e.getEmployeeCode(),
            e.getFullName(),
            x.getMonth(),
            x.getYear(),
            x.getStandardWorkingDays(),
            x.getWorkingDays(),
            x.getLeaveDays(),
            x.getAbsentDays(),
            x.getOvertimeHours(),
            x.getUpdatedAt()
        );
    }

    public static BonusPenaltyResponse bonus(BonusPenalty x) {
        Employee e = x.getEmployee();
        return new BonusPenaltyResponse(
            x.getId(),
            e.getId(),
            e.getEmployeeCode(),
            e.getFullName(),
            x.getMonth(),
            x.getYear(),
            x.getType(),
            x.getAmount(),
            x.getReason(),
            x.getCreatedAt()
        );
    }

    public static SalaryResponse salary(SalaryMonthly x) {
        Employee e = x.getEmployee();
        return new SalaryResponse(
            x.getId(),
            e.getId(),
            e.getEmployeeCode(),
            e.getFullName(),
            x.getMonth(),
            x.getYear(),
            x.getBaseSalary(),
            x.getAllowance(),
            x.getBonusTotal(),
            x.getPenaltyTotal(),
            x.getOvertimeSalary(),
            x.getWorkingSalary(),
            x.getFinalSalary(),
            x.getCalculatedAt()
        );
    }
}
