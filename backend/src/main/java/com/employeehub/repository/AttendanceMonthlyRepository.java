package com.employeehub.repository;
import com.employeehub.entity.AttendanceMonthly;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface AttendanceMonthlyRepository extends JpaRepository<AttendanceMonthly,Long>{
 Optional<AttendanceMonthly> findByEmployeeIdAndMonthAndYear(Long employeeId,Integer month,Integer year);
 List<AttendanceMonthly> findByMonthAndYearOrderByEmployeeEmployeeCodeAsc(Integer month,Integer year);
 List<AttendanceMonthly> findByEmployeeIdOrderByYearDescMonthDesc(Long employeeId);
}
