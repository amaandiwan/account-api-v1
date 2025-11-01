package com.bank.account.exception;

import java.util.HashMap;
import java.util.Map;

import javax.security.auth.login.AccountNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("status", 500);
        errorDetails.put("title", "Internal Server Error");
        errorDetails.put("detail", ex.getMessage());

        Map<String, Object> errorBody = new HashMap<>();
        errorBody.put("error", errorDetails);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorBody);
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleAccountNotFound(AccountNotFoundException ex) {
        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("status", 404);
        errorDetails.put("title", "Account Not Found");
        errorDetails.put("detail", ex.getMessage());

        Map<String, Object> errorBody = new HashMap<>();
        errorBody.put("error", errorDetails);

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorBody);
    }

}
