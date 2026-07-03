package com.example.librarysystem.config;

import com.example.librarysystem.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.sql.SQLException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Result<?>> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        String message = e.getMessage();
        log.error("数据完整性异常：{}", message, e);
        
        if (message != null) {
            if (message.contains("foreign key constraint") || message.contains("外键约束")) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Result.fail("操作失败：存在关联数据，无法执行此操作"));
            }
            if (message.contains("Duplicate entry") || message.contains("唯一约束") || message.contains("UNIQUE")) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Result.fail("操作失败：数据重复，请检查"));
            }
            if (message.contains("cannot be null") || message.contains("不能为空")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Result.fail("操作失败：必填字段不能为空"));
            }
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.fail("数据操作失败：" + message));
    }

    @ExceptionHandler(SQLException.class)
    public ResponseEntity<Result<?>> handleSQLException(SQLException e) {
        String message = e.getMessage();
        log.error("数据库异常：{}", message, e);
        
        if (message != null) {
            if (message.contains("foreign key constraint") || message.contains("外键约束")) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Result.fail("操作失败：存在关联数据，无法执行此操作"));
            }
            if (message.contains("Duplicate entry") || message.contains("唯一约束")) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Result.fail("操作失败：数据重复，请检查"));
            }
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.fail("数据库操作失败：" + message));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Result<?>> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException e) {
        log.error("文件上传大小超限：{}", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.fail("上传失败：文件大小超过限制"));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Result<?>> handleIllegalArgument(IllegalArgumentException e) {
        log.error("参数异常：{}", e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.fail("参数错误：" + e.getMessage()));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Result<?>> handleRuntimeException(RuntimeException e) {
        String message = e.getMessage();
        log.error("运行时异常：{}", message, e);
        
        if (message != null && message.contains("foreign key")) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Result.fail("操作失败：存在关联数据，无法执行此操作"));
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.fail("系统错误：" + message));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<?>> handleException(Exception e) {
        log.error("系统异常：{}", e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.fail("系统错误，请联系管理员"));
    }
}