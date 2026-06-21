package com.employeehub.repository;
import com.employeehub.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DepartmentRepository extends JpaRepository<Department,Long>{ boolean existsByDepartmentNameIgnoreCase(String name); }
