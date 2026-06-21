package com.employeehub.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="bonus_penalties", indexes=@Index(name="idx_bp_emp_month_year", columnList="employee_id,month,year"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BonusPenalty {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.EAGER, optional=false)
    @JoinColumn(name="employee_id", nullable=false)
    private Employee employee;
    @Column(nullable=false) private Integer month;
    @Column(nullable=false) private Integer year;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20)
    private BonusType type;
    @Column(nullable=false, precision=15, scale=2)
    private BigDecimal amount;
    @Column(nullable=false, length=500)
    private String reason;
    @Column(nullable=false, updatable=false)
    private LocalDateTime createdAt;
    @PrePersist void prePersist(){ if(createdAt==null) createdAt=LocalDateTime.now(); }
}
