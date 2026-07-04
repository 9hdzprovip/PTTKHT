package com.employeehub.service;

import com.employeehub.dto.Dtos.*;
import com.employeehub.entity.Position;
import com.employeehub.exception.BusinessException;
import com.employeehub.exception.ResourceNotFoundException;
import com.employeehub.repository.EmployeeRepository;
import com.employeehub.repository.PositionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PositionService {

    private final PositionRepository repo;
    private final EmployeeRepository employees;

    public List<PositionResponse> list() {
        return repo.findAll().stream()
            .sorted((a, b) -> a.getPositionName().compareToIgnoreCase(b.getPositionName()))
            .map(AppMapper::position)
            .toList();
    }

    public PositionResponse get(Long id) {
        return AppMapper.position(entity(id));
    }

    @Transactional
    public PositionResponse create(PositionRequest r) {
        if (repo.existsByPositionNameIgnoreCase(r.positionName().trim())) {
            throw new BusinessException("Chức vụ đã tồn tại");
        }
        Position x = Position.builder()
            .positionName(r.positionName().trim())
            .allowance(r.allowance())
            .salaryCoefficient(r.salaryCoefficient())
            .build();
        x = repo.save(x);
        return AppMapper.position(x);
    }

    @Transactional
    public PositionResponse update(Long id, PositionRequest r) {
        Position x = entity(id);
        if (!x.getPositionName().equalsIgnoreCase(r.positionName().trim()) &&
            repo.existsByPositionNameIgnoreCase(r.positionName().trim())) {
            throw new BusinessException("Chức vụ đã tồn tại");
        }
        x.setPositionName(r.positionName().trim());
        x.setAllowance(r.allowance());
        x.setSalaryCoefficient(r.salaryCoefficient());
        return AppMapper.position(repo.save(x));
    }

    @Transactional
    public void delete(Long id) {
        Position x = entity(id);
        long c = employees.countByPositionId(id);
        if (c > 0) {
            throw new BusinessException("Chức vụ đang có " + c + " nhân viên, không thể xóa");
        }
        repo.delete(x);
    }

    Position entity(Long id) {
        return repo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chức vụ"));
    }
}
