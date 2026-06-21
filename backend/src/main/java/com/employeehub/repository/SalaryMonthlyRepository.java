package com.employeehub.repository;
import com.employeehub.entity.SalaryMonthly;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface SalaryMonthlyRepository extends JpaRepository<SalaryMonthly,Long>{
 Optional<SalaryMonthly> findByEmployeeIdAndMonthAndYear(Long employeeId,Integer month,Integer year);
 List<SalaryMonthly> findByMonthAndYearOrderByFinalSalaryDesc(Integer month,Integer year);
 List<SalaryMonthly> findByEmployeeIdOrderByYearDescMonthDesc(Long employeeId);
}
