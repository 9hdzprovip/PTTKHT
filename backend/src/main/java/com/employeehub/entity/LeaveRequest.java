package com.employeehub.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Table(name="leave_requests", indexes={@Index(name="idx_leave_emp", columnList="employee_id"), @Index(name="idx_leave_status", columnList="status")})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaveRequest {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.EAGER, optional=false)
    @JoinColumn(name="employee_id", nullable=false)
    private Employee employee;
    @Column(nullable=false)
    private LocalDate startDate;
    @Column(nullable=false)
    private LocalDate endDate;
    @Column(nullable=false, length=30)
    private String leaveType;
    @Column(nullable=false, length=1000)
    private String reason;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20)
    private LeaveStatus status;
    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="approved_by")
    private UserAccount approvedBy;
    private LocalDateTime approvedAt;
    @Column(nullable=false, updatable=false)
    private LocalDateTime createdAt;
    @PrePersist void prePersist(){
        if(leaveType==null || leaveType.isBlank()) leaveType="ANNUAL";
        if(status==null) status=LeaveStatus.PENDING;
        if(createdAt==null) createdAt=LocalDateTime.now();
    }
}
