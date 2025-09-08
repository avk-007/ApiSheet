package com.example.serviceexercises.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Standard API response wrapper.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;

    public static <T> ApiResponse<T> ok(T d) {
        return new ApiResponse<>(true, "OK", d);
    }

    public static <T> ApiResponse<T> error(String m) {
        return new ApiResponse<>(false, m, null);
    }
}
