package com.employeehub.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name="user_accounts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserAccount {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, unique=true, length=80)
    private String username;
    @Column(nullable=false, unique=true, length=120)
    private String email;
    @Column(nullable=false, length=100)
    private String password;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20)
    private Role role;
    @OneToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="employee_id", unique=true)
    private Employee employee;
    @Column(nullable=false)
    private boolean enabled;
    private LocalDateTime lastLoginAt;
    @Column(nullable=false, updatable=false)
    private LocalDateTime createdAt;
    @PrePersist void prePersist(){
        if(role==null) role=Role.EMPLOYEE;
        if(createdAt==null) createdAt=LocalDateTime.now();
    }
}
