package com.employeehub.service;

import com.employeehub.dto.Dtos.*;
import com.employeehub.entity.*;
import com.employeehub.exception.BusinessException;
import com.employeehub.repository.EmployeeRepository;
import com.employeehub.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Set;

@Service @RequiredArgsConstructor
public class ProfileService {
    private final CurrentUserService currentUser; private final EmployeeRepository employees;
    @Value("${app.upload-dir}") private String uploadDir;
    public ProfileResponse get(){ UserAccount u=currentUser.get(); return new ProfileResponse(AppMapper.user(u),u.getEmployee()==null?null:AppMapper.employee(u.getEmployee())); }
    @Transactional public EmployeeResponse uploadAvatar(MultipartFile file){
        UserAccount u=currentUser.get(); if(u.getEmployee()==null) throw new BusinessException("Tài khoản chưa liên kết hồ sơ nhân viên");
        if(file==null||file.isEmpty()) throw new BusinessException("Vui lòng chọn ảnh");
        String type=file.getContentType()==null?"":file.getContentType().toLowerCase(); if(!Set.of("image/jpeg","image/png","image/webp").contains(type)) throw new BusinessException("Chỉ hỗ trợ JPG, PNG hoặc WEBP");
        String ext=type.endsWith("png")?"png":type.endsWith("webp")?"webp":"jpg"; String name="avatar-"+u.getId()+"-"+System.currentTimeMillis()+"."+ext;
        Path dir=Paths.get(uploadDir,"avatars").toAbsolutePath().normalize(); try{Files.createDirectories(dir);Files.copy(file.getInputStream(),dir.resolve(name),StandardCopyOption.REPLACE_EXISTING);}catch(IOException e){throw new BusinessException("Không thể lưu ảnh đại diện");}
        Employee e=u.getEmployee(); e.setAvatarUrl("/uploads/avatars/"+name); employees.save(e); return AppMapper.employee(e);
    }
}
