package com.employeehub.service;

import com.employeehub.dto.Dtos.*;
import com.employeehub.entity.*;
import com.employeehub.exception.*;
import com.employeehub.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository repo;
    private final UserAccountRepository accounts;
    private final DepartmentService departments;
    private final PositionService positions;

    public List<EmployeeResponse> list() {
        return repo.findAll().stream()
            .sorted((a, b) -> a.getEmployeeCode().compareToIgnoreCase(b.getEmployeeCode()))
            .map(AppMapper::employee)
            .toList();
    }

    public EmployeeResponse get(Long id) {
        return AppMapper.employee(entity(id));
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest r) {
        validateUnique(null, r);
        Employee x = new Employee();
        apply(x, r);
        x = repo.save(x);
        return AppMapper.employee(x);
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest r) {
        Employee x = entity(id);
        validateUnique(id, r);
        apply(x, r);
        x = repo.save(x);
        return AppMapper.employee(x);
    }

    @Transactional
    public void delete(Long id) {
        Employee x = entity(id);
        if (accounts.findByEmployeeId(id).isPresent()) {
            throw new BusinessException("Nhân viên đang được liên kết với tài khoản, hãy gỡ liên kết trước");
        }
        try {
            repo.delete(x);
            repo.flush();
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Nhân viên đã có dữ liệu chấm công/lương/nghỉ phép nên không thể xóa");
        }
    }

    public Employee entity(Long id) {
        return repo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên"));
    }

    private void apply(Employee x, EmployeeRequest r) {
        x.setEmployeeCode(r.employeeCode().trim().toUpperCase());
        x.setFullName(r.fullName().trim());
        x.setGender(blankToNull(r.gender()));
        x.setBirthDate(r.birthDate());
        x.setPhone(blankToNull(r.phone()));
        x.setEmail(r.email().trim().toLowerCase());
        x.setDepartment(r.departmentId() == null ? null : departments.entity(r.departmentId()));
        x.setPosition(r.positionId() == null ? null : positions.entity(r.positionId()));
        x.setBaseSalary(r.baseSalary());
        x.setHireDate(r.hireDate());
        x.setStatus(r.status() == null ? EmployeeStatus.ACTIVE : r.status());
    }

    private void validateUnique(Long id, EmployeeRequest r) {
        repo.findByEmployeeCodeIgnoreCase(r.employeeCode().trim())
            .filter(e -> !e.getId().equals(id))
            .ifPresent(e -> {
                throw new BusinessException("Mã nhân viên đã tồn tại");
            });
        repo.findByEmailIgnoreCase(r.email().trim())
            .filter(e -> !e.getId().equals(id))
            .ifPresent(e -> {
                throw new BusinessException("Email nhân viên đã tồn tại");
            });
        if (r.phone() != null && !r.phone().isBlank()) {
            repo.findAll().stream()
                .filter(e -> r.phone().trim().equals(e.getPhone()) && !e.getId().equals(id))
                .findAny()
                .ifPresent(e -> {
                    throw new BusinessException("Số điện thoại đã tồn tại");
                });
        }
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
