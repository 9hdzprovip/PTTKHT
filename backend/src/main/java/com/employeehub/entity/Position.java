package com.employeehub.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="positions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Position {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="position_name", nullable=false, unique=true, length=120)
    private String positionName;
    @Column(nullable=false, precision=15, scale=2)
    private BigDecimal allowance;
    @Column(nullable=false, precision=6, scale=2)
    private BigDecimal salaryCoefficient;
    @Column(nullable=false, updatable=false)
    private LocalDateTime createdAt;
    @PrePersist void prePersist(){
        if(allowance==null) allowance=BigDecimal.ZERO;
        if(salaryCoefficient==null) salaryCoefficient=BigDecimal.ONE;
        if(createdAt==null) createdAt=LocalDateTime.now();
    }
}
