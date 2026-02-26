package com.gdou.suyuan1.web;

import com.gdou.suyuan1.common.ApiCode;
import com.gdou.suyuan1.common.ApiResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<ApiResponse<Void>> handleValidation(Exception e) {
        String msg = e.getMessage();
        log.warn("Validation error: {}", msg, e);
        return new ResponseEntity<>(ApiResponse.error(ApiCode.BAD_REQUEST.code(), msg), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleOther(Exception e) {
        log.error("Unhandled exception: {}", e.getMessage(), e);
        return new ResponseEntity<>(ApiResponse.error(ApiCode.INTERNAL_ERROR.code(), e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

