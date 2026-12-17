package com.example.UnityChessApplication.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor  // 기본 생성자
@AllArgsConstructor // 모든 필드(userId, password, nickname)를 받는 생성자 추가
public class UserDto {
    private String userId;
    private String password;
    private String nickname;
}
