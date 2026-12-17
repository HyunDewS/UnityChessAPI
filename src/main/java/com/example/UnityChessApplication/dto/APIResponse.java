package com.example.UnityChessApplication.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
public class APIResponse<T> {
    private boolean success;
    private String message;
    private T data;

    // 성공 응답을 위한 정적 팩토리 메서드
    public static <T> APIResponse<T> success(String message, T data) {
        return new APIResponse<>(true, message, data);
    }

    // 실패 응답을 위한 정적 팩토리 메서드
    public static <T> APIResponse<T> error(String message) {
        return new APIResponse<>(false, message, null);
    }
}
