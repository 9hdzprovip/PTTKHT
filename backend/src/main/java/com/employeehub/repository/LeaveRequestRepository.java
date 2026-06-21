package com.employeehub.repository;
import com.employeehub.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest,Long>{
 List<LeaveRequest> findAllByOrderByCreatedAtDesc();
 List<LeaveRequest> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);
 long countByStatus(LeaveStatus status);
 List<LeaveRequest> findByEmployeeIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(Long employeeId, LeaveStatus status, LocalDate end, LocalDate start);
}
