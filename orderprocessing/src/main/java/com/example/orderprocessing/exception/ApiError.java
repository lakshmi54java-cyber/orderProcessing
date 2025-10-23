package com.example.orderprocessing.exception;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@Builder
public class ApiError {
    private Instant timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private List<FieldErrorItem> errors;

    @Data
    @Builder
    public static class FieldErrorItem {
        private String field;
        private String message;
        private Object rejectedValue;
    }
}