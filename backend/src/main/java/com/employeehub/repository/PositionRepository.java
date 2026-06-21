package com.employeehub.repository;
import com.employeehub.entity.Position;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PositionRepository extends JpaRepository<Position,Long>{ boolean existsByPositionNameIgnoreCase(String name); }
