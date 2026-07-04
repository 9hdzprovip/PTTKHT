package com.employeehub.service;

import com.employeehub.dto.Dtos.*;
import com.employeehub.entity.*;
import com.employeehub.exception.*;
import com.employeehub.repository.*;
import com.employeehub.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceMonthlyRepository repo;
    private final EmployeeRepository employees;
    private final EmployeeService employeeService;
    private final LeaveRequestRepository leaves;
    private final CurrentUserService currentUser;

    public List<AttendanceResponse> list(int month, int year) {
        validateMonthYear(month, year);
        return repo.findByMonthAndYearOrderByEmployeeEmployeeCodeAsc(month, year).stream()
            .map(AppMapper::attendance)
            .toList();
    }

    public List<AttendanceResponse> mine() {
        UserAccount u = currentUser.get();
        if (u.getEmployee() == null) {
            throw new BusinessException("Tài khoản chưa liên kết nhân viên");
        }
        return repo.findByEmployeeIdOrderByYearDescMonthDesc(u.getEmployee().getId()).stream()
            .map(AppMapper::attendance)
            .toList();
    }

    @Transactional
    public AttendanceResponse save(AttendanceRequest r) {
        validateMonthYear(r.month(), r.year());
        Employee e = employeeService.entity(r.employeeId());
        AttendanceMonthly x = repo.findByEmployeeIdAndMonthAndYear(e.getId(), r.month(), r.year())
            .orElseGet(AttendanceMonthly::new);
        x.setEmployee(e);
        x.setMonth(r.month());
        x.setYear(r.year());
        x.setStandardWorkingDays(r.standardWorkingDays());
        x.setWorkingDays(r.workingDays());
        x.setLeaveDays(r.leaveDays());
        x.setAbsentDays(r.absentDays());
        x.setOvertimeHours(r.overtimeHours());
        x = repo.save(x);
        return AppMapper.attendance(x);
    }

    @Transactional
    public void delete(Long id) {
        AttendanceMonthly x = repo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy dữ liệu chấm công"));
        repo.delete(x);
    }

    public byte[] template(int month, int year) {
        validateMonthYear(month, year);
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sh = wb.createSheet("Cham cong " + month + "-" + year);
            Row h = sh.createRow(0);
            String[] heads = {"Ma_nhan_vien", "Ho_ten", "Ngay_cong_chuan", "Ngay_cong_thuc_te", "Gio_tang_ca"};
            CellStyle header = wb.createCellStyle();
            Font f = wb.createFont();
            f.setBold(true);
            header.setFont(f);
            for (int i = 0; i < heads.length; i++) {
                Cell c = h.createCell(i);
                c.setCellValue(heads[i]);
                c.setCellStyle(header);
            }
            int row = 1;
            for (Employee e : employees.findAll().stream().sorted(Comparator.comparing(Employee::getEmployeeCode)).toList()) {
                Row r = sh.createRow(row++);
                r.createCell(0).setCellValue(e.getEmployeeCode());
                r.createCell(1).setCellValue(e.getFullName());
                r.createCell(2).setCellValue(22);
                r.createCell(3).setCellValue(22);
                r.createCell(4).setCellValue(0);
            }
            for (int i = 0; i < heads.length; i++) {
                sh.autoSizeColumn(i);
            }
            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new BusinessException("Không thể tạo file mẫu");
        }
    }

    @Transactional
    public ImportResult importExcel(MultipartFile file, int month, int year) {
        validateMonthYear(month, year);
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Vui lòng chọn file Excel");
        }
        List<String> errors = new ArrayList<>();
        int total = 0;
        int success = 0;
        DataFormatter fmt = new DataFormatter();
        try (Workbook wb = WorkbookFactory.create(file.getInputStream())) {
            Sheet sh = wb.getSheetAt(0);
            if (sh.getPhysicalNumberOfRows() < 2) {
                throw new BusinessException("File Excel không có dữ liệu");
            }
            Map<String, Integer> headers = readHeaders(sh.getRow(0), fmt);
            require(headers, "ma_nhan_vien");
            require(headers, "ngay_cong_chuan");
            require(headers, "ngay_cong_thuc_te");
            require(headers, "gio_tang_ca");
            for (int i = 1; i <= sh.getLastRowNum(); i++) {
                Row row = sh.getRow(i);
                if (row == null) continue;
                String code = text(row, headers.get("ma_nhan_vien"), fmt).trim();
                if (code.isBlank()) continue;
                total++;
                try {
                    Employee e = employees.findByEmployeeCodeIgnoreCase(code)
                        .orElseThrow(() -> new BusinessException("Không tìm thấy mã nhân viên " + code));
                    int standard = integer(row, headers.get("ngay_cong_chuan"), fmt);
                    int working = integer(row, headers.get("ngay_cong_thuc_te"), fmt);
                    BigDecimal ot = decimal(row, headers.get("gio_tang_ca"), fmt);
                    int leave = countApprovedWeekdays(e.getId(), month, year);
                    int absent = Math.max(0, standard - working - leave);
                    AttendanceMonthly x = repo.findByEmployeeIdAndMonthAndYear(e.getId(), month, year)
                        .orElseGet(AttendanceMonthly::new);
                    x.setEmployee(e);
                    x.setMonth(month);
                    x.setYear(year);
                    x.setStandardWorkingDays(standard);
                    x.setWorkingDays(working);
                    x.setLeaveDays(leave);
                    x.setAbsentDays(absent);
                    x.setOvertimeHours(ot);
                    repo.save(x);
                    success++;
                } catch (Exception ex) {
                    errors.add("Dòng " + (i + 1) + ": " + ex.getMessage());
                }
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("Không đọc được file Excel: " + e.getMessage());
        }
        return new ImportResult(total, success, errors.size(), errors);
    }

    private int countApprovedWeekdays(Long employeeId, int month, int year) {
        LocalDate first = LocalDate.of(year, month, 1);
        LocalDate last = first.withDayOfMonth(first.lengthOfMonth());
        List<LeaveRequest> ranges = leaves.findByEmployeeIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            employeeId, LeaveStatus.APPROVED, last, first
        );
        Set<LocalDate> days = new HashSet<>();
        for (LeaveRequest r : ranges) {
            LocalDate s = r.getStartDate().isBefore(first) ? first : r.getStartDate();
            LocalDate e = r.getEndDate().isAfter(last) ? last : r.getEndDate();
            for (LocalDate d = s; !d.isAfter(e); d = d.plusDays(1)) {
                if (d.getDayOfWeek() != DayOfWeek.SATURDAY && d.getDayOfWeek() != DayOfWeek.SUNDAY) {
                    days.add(d);
                }
            }
        }
        return days.size();
    }

    private Map<String, Integer> readHeaders(Row row, DataFormatter f) {
        Map<String, Integer> m = new HashMap<>();
        for (Cell c : row) {
            m.put(normalize(f.formatCellValue(c)), c.getColumnIndex());
        }
        return m;
    }

    private String normalize(String s) {
        return s.trim().toLowerCase().replace(' ', '_');
    }

    private void require(Map<String, Integer> h, String key) {
        if (!h.containsKey(key)) {
            throw new BusinessException("Thiếu cột " + key);
        }
    }

    private String text(Row r, int i, DataFormatter f) {
        Cell c = r.getCell(i);
        return c == null ? "" : f.formatCellValue(c);
    }

    private int integer(Row r, int i, DataFormatter f) {
        try {
            return new BigDecimal(text(r, i, f).replace(",", ".")).intValueExact();
        } catch (Exception e) {
            throw new BusinessException("Giá trị ngày công không hợp lệ");
        }
    }

    private BigDecimal decimal(Row r, int i, DataFormatter f) {
        try {
            String s = text(r, i, f).replace(",", ".");
            return s.isBlank() ? BigDecimal.ZERO : new BigDecimal(s);
        } catch (Exception e) {
            throw new BusinessException("Giờ tăng ca không hợp lệ");
        }
    }

    private void validateMonthYear(int month, int year) {
        if (month < 1 || month > 12 || year < 2000 || year > 2100) {
            throw new BusinessException("Tháng/năm không hợp lệ");
        }
    }
}
