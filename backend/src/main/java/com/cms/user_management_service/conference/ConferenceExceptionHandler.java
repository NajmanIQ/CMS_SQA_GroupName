package com.cms.user_management_service.conference;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ConferenceExceptionHandler {

    @ExceptionHandler(DuplicateConferenceCodeException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicate(DuplicateConferenceCodeException ex) {
        return error(HttpStatus.CONFLICT, "DUPLICATE_CONFERENCE_CODE", ex.getMessage());
    }

    @ExceptionHandler(ConferenceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(ConferenceNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, "CONFERENCE_NOT_FOUND", ex.getMessage());
    }

    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String code, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", code);
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
