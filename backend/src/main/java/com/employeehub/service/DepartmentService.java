package com.employeehub.service;

import com.employeehub.dto.Dtos.*;
import com.employeehub.entity.Department;
import com.employeehub.exception.BusinessException;
import com.employeehub.exception.ResourceNotFoundException;
import com.employeehub.repository.DepartmentRepository;
import com.employeehub.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository repo;
    private final EmployeeRepository employees;

    public List<DepartmentResponse> list() {
        return repo.findAll().stream()
            .sorted((a, b) -> a.getDepartmentName().compareToIgnoreCase(b.getDepartmentName()))
            .map(AppMapper::department)
            .toList();
    }

    public DepartmentResponse get(Long id) {
        return AppMapper.department(entity(id));
    }

    @Transactional
    public DepartmentResponse create(DepartmentRequest r) {
        if (repo.existsByDepartmentNameIgnoreCase(r.departmentName().trim())) {
            throw new BusinessException("Phòng ban đã tồn tại");
        }
        Department x = Department.builder()
            .departmentName(r.departmentName().trim())
            .description(r.description().trim())
            .build();
        x = repo.save(x);
        return AppMapper.department(x);
    }

    @Transactional
    public DepartmentResponse update(Long id, DepartmentRequest r) {
        Department x = entity(id);
        if (!x.getDepartmentName().equalsIgnoreCase(r.departmentName().trim()) &&
            repo.existsByDepartmentNameIgnoreCase(r.departmentName().trim())) {
            throw new BusinessException("Phòng ban đã tồn tại");
        }
        x.setDepartmentName(r.departmentName().trim());
        x.setDescription(r.description().trim());
        return AppMapper.department(repo.save(x));
    }

    @Transactional
    public void delete(Long id) {
        Department x = entity(id);
        long c = employees.countByDepartmentId(id);
        if (c > 0) {
            throw new BusinessException("Phòng ban đang có " + c + " nhân viên, không thể xóa");
        }
        repo.delete(x);
    }

    Department entity(Long id) {
        return repo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng ban"));
    }
}
