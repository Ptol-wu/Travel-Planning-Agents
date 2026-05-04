package com.travel.agent.exception;

import com.travel.agent.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<Result<Void>> handleSecurityException(SecurityException e) {
        log.warn("安全异常: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Result.error(403, "请求被拒绝，请检查输入内容"));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusinessException(BusinessException e) {
        log.warn("业务异常 [code={}]: {}", e.getCode(), e.getMessage());
        return ResponseEntity.status(e.getHttpStatus())
                .body(Result.error(e.getCode(), e.getMessage()));
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Result<Void>> handleBadRequestException(BadRequestException e) {
        log.warn("请求参数错误: {}", e.getMessage());
        return ResponseEntity.badRequest()
                .body(Result.error(400, e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Map<String, String>>> handleValidationException(MethodArgumentNotValidException e) {
        log.debug("参数校验异常");
        Map<String, String> errors = new HashMap<>();
        e.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, sanitizeErrorMessage(errorMessage));
        });
        return ResponseEntity.badRequest()
                .body(Result.error(400, "参数校验失败: " + errors));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Result<Void>> handleIllegalArgumentException(IllegalArgumentException e) {
        log.debug("非法参数: {}", e.getMessage());
        return ResponseEntity.badRequest()
                .body(Result.error(400, "请求参数无效"));
    }

    @ExceptionHandler(java.util.concurrent.CompletionException.class)
    public ResponseEntity<Result<Void>> handleCompletionException(java.util.concurrent.CompletionException e) {
        log.error("异步任务执行失败", e);
        return ResponseEntity.internalServerError()
                .body(Result.error(500, "服务处理超时，请稍后重试"));
    }

    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    public ResponseEntity<Result<Void>> handleNoResourceFoundException(org.springframework.web.servlet.resource.NoResourceFoundException e) {
        log.debug("资源未找到: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Result.error(404, "资源未找到"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleGeneralException(Exception e) {
        log.error("系统内部错误 [type={}]: {}", e.getClass().getSimpleName(), e.getMessage(), e);
        
        if (isClientError(e)) {
            return ResponseEntity.badRequest()
                    .body(Result.error(400, "请求处理失败，请检查输入"));
        }
        
        return ResponseEntity.internalServerError()
                .body(Result.error(500, "服务器内部错误，请联系管理员"));
    }

    private boolean isClientError(Exception e) {
        return e instanceof IllegalArgumentException 
                || e instanceof IllegalStateException
                || e instanceof java.net.SocketTimeoutException;
    }

    private String sanitizeErrorMessage(String message) {
        if (message == null || message.isBlank()) {
            return "字段值无效";
        }
        
        String sanitized = message.replaceAll("(?i)(password|secret|token|key|credential)", "***");
        if (sanitized.length() > 100) {
            sanitized = sanitized.substring(0, 100) + "...";
        }
        return sanitized;
    }
}
