package com.employeehub.controller;
import com.employeehub.dto.Dtos.*; import com.employeehub.service.ProfileService; import lombok.RequiredArgsConstructor; import org.springframework.http.MediaType; import org.springframework.web.bind.annotation.*; import org.springframework.web.multipart.MultipartFile;
@RestController @RequestMapping("/api/profile") @RequiredArgsConstructor
public class ProfileController { private final ProfileService service; @GetMapping public ProfileResponse get(){return service.get();} @PostMapping(value="/avatar",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public EmployeeResponse avatar(@RequestPart("file") MultipartFile file){return service.uploadAvatar(file);} }
