package com.employeehub.controller;

import com.employeehub.dto.Dtos.*;
import com.employeehub.service.AttendanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService service;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<AttendanceResponse> list(@RequestParam int month, @RequestParam int year) {
        return service.list(month, year);
    }

    @GetMapping("/mine")
    public List<AttendanceResponse> mine() {
        return service.mine();
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public AttendanceResponse save(@Valid @RequestBody AttendanceRequest r) {
        return service.save(r);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiMessage delete(@PathVariable Long id) {
        service.delete(id);
        return new ApiMessage("Đã xóa chấm công");
    }

    @GetMapping("/template")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> template(@RequestParam int month, @RequestParam int year) {
        byte[] b = service.template(month, year);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=attendance-template-" + month + "-" + year + ".xlsx")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(b);
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ImportResult upload(@RequestPart("file") MultipartFile file, @RequestParam int month, @RequestParam int year) {
        return service.importExcel(file, month, year);
    }
}
