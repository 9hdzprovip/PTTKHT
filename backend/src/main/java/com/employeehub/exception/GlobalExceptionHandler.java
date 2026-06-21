package com.employeehub.exception;

import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<Map<String,Object>> notFound(ResourceNotFoundException ex){ return body(HttpStatus.NOT_FOUND, ex.getMessage()); }

    @ExceptionHandler({BusinessException.class, IllegalArgumentException.class})
    ResponseEntity<Map<String,Object>> badRequest(RuntimeException ex){ return body(HttpStatus.BAD_REQUEST, ex.getMessage()); }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String,Object>> validation(MethodArgumentNotValidException ex){
        Map<String,String> errors=new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e->errors.putIfAbsent(e.getField(), e.getDefaultMessage()));
        Map<String,Object> payload=new LinkedHashMap<>();
        payload.put("status",400); payload.put("message","Dữ liệu không hợp lệ"); payload.put("errors",errors);
        return ResponseEntity.badRequest().body(payload);
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<Map<String,Object>> denied(AccessDeniedException ex){ return body(HttpStatus.FORBIDDEN,"Bạn không có quyền thực hiện thao tác này"); }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<Map<String,Object>> maxUpload(MaxUploadSizeExceededException ex){ return body(HttpStatus.PAYLOAD_TOO_LARGE,"File vượt quá dung lượng cho phép"); }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Map<String,Object>> other(Exception ex){
        ex.printStackTrace();
        return body(HttpStatus.INTERNAL_SERVER_ERROR,"Lỗi hệ thống: "+ex.getMessage());
    }

    private ResponseEntity<Map<String,Object>> body(HttpStatus status,String message){
        Map<String,Object> payload=new LinkedHashMap<>(); payload.put("status",status.value()); payload.put("message",message);
        return ResponseEntity.status(status).body(payload);
    }
}
