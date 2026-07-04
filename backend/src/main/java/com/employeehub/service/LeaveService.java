package com.employeehub.service;

import com.employeehub.dto.Dtos.*;
import com.employeehub.entity.*;
import com.employeehub.exception.*;
import com.employeehub.repository.LeaveRequestRepository;
import com.employeehub.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRequestRepository repo;
    private final CurrentUserService currentUser;

    public List<LeaveResponse> all() {
        return repo.findAllByOrderByCreatedAtDesc().stream()
            .map(AppMapper::leave)
            .toList();
    }

    public List<LeaveResponse> mine() {
        return repo.findByEmployeeIdOrderByCreatedAtDesc(requireEmployee().getId()).stream()
            .map(AppMapper::leave)
            .toList();
    }

    @Transactional
    public LeaveResponse createMine(LeaveCreateRequest r) {
        if (r.endDate().isBefore(r.startDate())) {
            throw new BusinessException("Ngày kết thúc phải lớn hơn hoặc bằng ngày bắt đầu");
        }
        Employee e = requireEmployee();
        boolean overlap = repo.findByEmployeeIdOrderByCreatedAtDesc(e.getId()).stream()
            .anyMatch(x -> x.getStatus() != LeaveStatus.REJECTED &&
                !r.endDate().isBefore(x.getStartDate()) &&
                !r.startDate().isAfter(x.getEndDate()));
        if (overlap) {
            throw new BusinessException("Khoảng nghỉ bị trùng với một đơn đang tồn tại");
        }
        LeaveRequest x = LeaveRequest.builder()
            .employee(e)
            .startDate(r.startDate())
            .endDate(r.endDate())
            .leaveType(r.leaveType().trim())
            .reason(r.reason().trim())
            .status(LeaveStatus.PENDING)
            .build();
        x = repo.save(x);
        return AppMapper.leave(x);
    }

    @Transactional
    public LeaveResponse decide(Long id, LeaveDecisionRequest r) {
        if (r.status() == LeaveStatus.PENDING) {
            throw new BusinessException("Quyết định phải là APPROVED hoặc REJECTED");
        }
        LeaveRequest x = entity(id);
        if (x.getStatus() != LeaveStatus.PENDING) {
            throw new BusinessException("Đơn này đã được xử lý");
        }
        UserAccount u = currentUser.get();
        x.setStatus(r.status());
        x.setApprovedBy(u);
        x.setApprovedAt(LocalDateTime.now());
        x = repo.save(x);
        return AppMapper.leave(x);
    }

    @Transactional
    public void deleteMine(Long id) {
        LeaveRequest x = entity(id);
        Employee e = requireEmployee();
        if (!x.getEmployee().getId().equals(e.getId())) {
            throw new BusinessException("Bạn không thể xóa đơn của người khác");
        }
        if (x.getStatus() != LeaveStatus.PENDING) {
            throw new BusinessException("Chỉ được xóa đơn đang chờ duyệt");
        }
        repo.delete(x);
    }

    public LeaveRequest entity(Long id) {
        return repo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn nghỉ phép"));
    }

    private Employee requireEmployee() {
        UserAccount u = currentUser.get();
        if (u.getEmployee() == null) {
            throw new BusinessException("Tài khoản chưa liên kết với hồ sơ nhân viên");
        }
        return u.getEmployee();
    }
}
