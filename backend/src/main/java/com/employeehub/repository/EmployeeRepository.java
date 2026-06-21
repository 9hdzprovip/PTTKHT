package com.employeehub.repository;
import com.employeehub.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface EmployeeRepository extends JpaRepository<Employee,Long>{
 boolean existsByEmployeeCodeIgnoreCase(String code); boolean existsByEmailIgnoreCase(String email); boolean existsByPhone(String phone);
 Optional<Employee> findByEmployeeCodeIgnoreCase(String code); Optional<Employee> findByEmailIgnoreCase(String email);
 long countByDepartmentId(Long id); long countByPositionId(Long id);
}
