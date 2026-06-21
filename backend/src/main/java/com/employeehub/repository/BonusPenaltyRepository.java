package com.employeehub.repository;
import com.employeehub.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface BonusPenaltyRepository extends JpaRepository<BonusPenalty,Long>{
 List<BonusPenalty> findByMonthAndYearOrderByCreatedAtDesc(Integer month,Integer year);
 List<BonusPenalty> findByEmployeeIdAndMonthAndYear(Long employeeId,Integer month,Integer year);
 List<BonusPenalty> findByEmployeeIdOrderByYearDescMonthDesc(Long employeeId);
}
