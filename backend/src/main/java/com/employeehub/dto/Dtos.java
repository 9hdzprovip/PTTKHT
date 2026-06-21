package com.employeehub.dto;

import com.employeehub.entity.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class Dtos {
    private Dtos() {}

    public record LoginRequest(@NotBlank String identifier, @NotBlank String password) {}
    public record AuthResponse(String token, UserView user) {}
    public record UserView(Long id, String username, String email, Role role, Long employeeId,
                           String employeeName, String avatarUrl, boolean enabled, LocalDateTime lastLoginAt) {}
    public record ApiMessage(String message) {}

    public record DepartmentRequest(@NotBlank @Size(max=120) String departmentName,
                                    @NotBlank @Size(max=500) String description) {}
    public record DepartmentResponse(Long id, String departmentName, String description, LocalDateTime createdAt) {}

    public record PositionRequest(@NotBlank @Size(max=120) String positionName,
                                  @NotNull @DecimalMin("0") BigDecimal allowance,
                                  @NotNull @DecimalMin("0.1") BigDecimal salaryCoefficient) {}
    public record PositionResponse(Long id, String positionName, BigDecimal allowance,
                                   BigDecimal salaryCoefficient, LocalDateTime createdAt) {}

    public record EmployeeRequest(
            @NotBlank @Size(max=20) String employeeCode,
            @NotBlank @Size(max=120) String fullName,
            @Size(max=10) String gender,
            LocalDate birthDate,
            @Size(max=20) String phone,
            @NotBlank @Email @Size(max=120) String email,
            Long departmentId,
            Long positionId,
            @NotNull @DecimalMin("0") BigDecimal baseSalary,
            @NotNull LocalDate hireDate,
            EmployeeStatus status
    ) {}
    public record EmployeeResponse(Long id, String employeeCode, String fullName, String gender,
                                   LocalDate birthDate, String phone, String email,
                                   Long departmentId, String departmentName,
                                   Long positionId, String positionName,
                                   BigDecimal allowance, BigDecimal salaryCoefficient,
                                   BigDecimal baseSalary, LocalDate hireDate, EmployeeStatus status,
                                   String avatarUrl, LocalDateTime createdAt) {}

    public record AccountRequest(
            @NotBlank @Size(min=3,max=80) String username,
            @NotBlank @Email @Size(max=120) String email,
            @Size(min=6,max=100) String password,
            @NotNull Role role,
            Long employeeId,
            Boolean enabled
    ) {}
    public record AccountResponse(Long id, String username, String email, Role role,
                                  Long employeeId, String employeeName, boolean enabled,
                                  LocalDateTime lastLoginAt, LocalDateTime createdAt) {}
    public record PasswordRequest(@NotBlank @Size(min=6,max=100) String password) {}

    public record LeaveCreateRequest(@NotNull LocalDate startDate, @NotNull LocalDate endDate,
                                     @NotBlank @Size(max=30) String leaveType,
                                     @NotBlank @Size(max=1000) String reason) {}
    public record LeaveDecisionRequest(@NotNull LeaveStatus status) {}
    public record LeaveResponse(Long id, Long employeeId, String employeeCode, String employeeName,
                                LocalDate startDate, LocalDate endDate, String leaveType,
                                String reason, LeaveStatus status, String approvedBy,
                                LocalDateTime approvedAt, LocalDateTime createdAt) {}

    public record AttendanceRequest(@NotNull Long employeeId,
                                    @NotNull @Min(1) @Max(12) Integer month,
                                    @NotNull @Min(2000) @Max(2100) Integer year,
                                    @NotNull @Min(1) Integer standardWorkingDays,
                                    @NotNull @Min(0) Integer workingDays,
                                    @NotNull @Min(0) Integer leaveDays,
                                    @NotNull @Min(0) Integer absentDays,
                                    @NotNull @DecimalMin("0") BigDecimal overtimeHours) {}
    public record AttendanceResponse(Long id, Long employeeId, String employeeCode, String employeeName,
                                     Integer month, Integer year, Integer standardWorkingDays,
                                     Integer workingDays, Integer leaveDays, Integer absentDays,
                                     BigDecimal overtimeHours, LocalDateTime updatedAt) {}

    public record BonusPenaltyRequest(@NotNull Long employeeId,
                                      @NotNull @Min(1) @Max(12) Integer month,
                                      @NotNull @Min(2000) @Max(2100) Integer year,
                                      @NotNull BonusType type,
                                      @NotNull @DecimalMin(value="0", inclusive=false) BigDecimal amount,
                                      @NotBlank @Size(max=500) String reason) {}
    public record BonusPenaltyResponse(Long id, Long employeeId, String employeeCode, String employeeName,
                                       Integer month, Integer year, BonusType type, BigDecimal amount,
                                       String reason, LocalDateTime createdAt) {}

    public record SalaryResponse(Long id, Long employeeId, String employeeCode, String employeeName,
                                 Integer month, Integer year, BigDecimal baseSalary, BigDecimal allowance,
                                 BigDecimal bonusTotal, BigDecimal penaltyTotal,
                                 BigDecimal overtimeSalary, BigDecimal workingSalary,
                                 BigDecimal finalSalary, LocalDateTime calculatedAt) {}

    public record RankingItem(String name, BigDecimal value) {}
    public record DepartmentDistribution(String name, long value) {}
    public record DashboardResponse(long employees, long pendingLeaves, BigDecimal totalSalary,
                                    long absentEmployees, BigDecimal bonusTotal, BigDecimal penaltyTotal,
                                    List<RankingItem> topSalary, List<RankingItem> topOvertime,
                                    List<DepartmentDistribution> departmentDistribution) {}

    public record ActivityLogResponse(Long id, Long userId, String username, String module,
                                      String action, String description, Integer month, Integer year,
                                      LocalDateTime createdAt) {}
    public record ImportResult(int totalRows, int successRows, int errorRows, List<String> errors) {}
    public record ProfileResponse(UserView user, EmployeeResponse employee) {}
}
