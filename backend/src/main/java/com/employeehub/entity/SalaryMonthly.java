package com.employeehub.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="salary_monthly", uniqueConstraints=@UniqueConstraint(name="uk_salary_emp_month_year", columnNames={"employee_id","month","year"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SalaryMonthly {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.EAGER, optional=false)
    @JoinColumn(name="employee_id", nullable=false)
    private Employee employee;
    @Column(nullable=false) private Integer month;
    @Column(nullable=false) private Integer year;
    @Column(nullable=false, precision=15, scale=2) private BigDecimal baseSalary;
    @Column(nullable=false, precision=15, scale=2) private BigDecimal allowance;
    @Column(nullable=false, precision=15, scale=2) private BigDecimal bonusTotal;
    @Column(nullable=false, precision=15, scale=2) private BigDecimal penaltyTotal;
    @Column(nullable=false, precision=15, scale=2) private BigDecimal overtimeSalary;
    @Column(nullable=false, precision=15, scale=2) private BigDecimal workingSalary;
    @Column(nullable=false, precision=15, scale=2) private BigDecimal finalSalary;
    @Column(nullable=false) private LocalDateTime calculatedAt;
    @PrePersist @PreUpdate void prePersist(){ if(calculatedAt==null) calculatedAt=LocalDateTime.now(); }
}
