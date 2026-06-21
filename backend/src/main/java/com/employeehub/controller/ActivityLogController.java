package com.employeehub.controller;
import com.employeehub.dto.Dtos.ActivityLogResponse; import com.employeehub.service.ActivityLogService; import lombok.RequiredArgsConstructor; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/activity-logs") @RequiredArgsConstructor @PreAuthorize("hasRole('ADMIN')")
public class ActivityLogController { private final ActivityLogService service; @GetMapping public List<ActivityLogResponse> list(@RequestParam(required=false) String module){return service.list(module);} }
