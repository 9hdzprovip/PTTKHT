package com.employeehub.repository;
import com.employeehub.entity.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ActivityLogRepository extends JpaRepository<ActivityLog,Long>{
 List<ActivityLog> findTop100ByOrderByCreatedAtDesc();
 List<ActivityLog> findTop100ByModuleOrderByCreatedAtDesc(String module);
}
