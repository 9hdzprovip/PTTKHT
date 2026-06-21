package com.employeehub.service;

import com.employeehub.dto.Dtos.ActivityLogResponse;
import com.employeehub.entity.*;
import com.employeehub.repository.ActivityLogRepository;
import com.employeehub.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service @RequiredArgsConstructor
public class ActivityLogService {
    private final ActivityLogRepository repository; private final CurrentUserService currentUser;
    public void log(String module,String action,String description){ log(module,action,description,null,null); }
    public void log(String module,String action,String description,Integer month,Integer year){
        UserAccount u=currentUser.get(); repository.save(ActivityLog.builder().userId(u.getId()).username(u.getUsername()).module(module).action(action).description(description).month(month).year(year).build());
    }
    public List<ActivityLogResponse> list(String module){
        return (module==null||module.isBlank()?repository.findTop100ByOrderByCreatedAtDesc():repository.findTop100ByModuleOrderByCreatedAtDesc(module)).stream().map(AppMapper::log).toList();
    }
}
