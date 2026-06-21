package com.employeehub.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="attendance_monthly", uniqueConstraints=@UniqueConstraint(name="uk_attendance_emp_month_year", columnNames={"employee_id","month","year"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AttendanceMonthly {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.EAGER, optional=false)
    @JoinColumn(name="employee_id", nullable=false)
    private Employee employee;
    @Column(nullable=false) private Integer month;
    @Column(nullable=false) private Integer year;
    @Column(nullable=false) private Integer standardWorkingDays;
    @Column(nullable=false) private Integer workingDays;
    @Column(nullable=false) private Integer leaveDays;
    @Column(nullable=false) private Integer absentDays;
    @Column(nullable=false, precision=8, scale=2) private BigDecimal overtimeHours;
    @Column(nullable=false, updatable=false) private LocalDateTime createdAt;
    @Column(nullable=false) private LocalDateTime updatedAt;
    @PrePersist void prePersist(){
        if(standardWorkingDays==null) standardWorkingDays=22;
        if(workingDays==null) workingDays=0;
        if(leaveDays==null) leaveDays=0;
        if(absentDays==null) absentDays=0;
        if(overtimeHours==null) overtimeHours=BigDecimal.ZERO;
        if(createdAt==null) createdAt=LocalDateTime.now();
        updatedAt=LocalDateTime.now();
    }
    @PreUpdate void preUpdate(){ updatedAt=LocalDateTime.now(); }
}
