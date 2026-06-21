package com.employeehub.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name="activity_logs", indexes=@Index(name="idx_log_module_time", columnList="module,created_at"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ActivityLog {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private String username;
    @Column(nullable=false, length=80) private String module;
    @Column(nullable=false, length=40) private String action;
    @Column(nullable=false, length=1500) private String description;
    private Integer month;
    private Integer year;
    @Column(nullable=false, updatable=false) private LocalDateTime createdAt;
    @PrePersist void prePersist(){ if(createdAt==null) createdAt=LocalDateTime.now(); }
}
