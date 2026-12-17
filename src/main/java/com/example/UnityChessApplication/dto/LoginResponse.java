package com.example.UnityChessApplication.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String token;        // C# 서버가 검증 및 보관할 JWT 토큰
    private String nickname;     // 체스판 표시용 닉네임
    private int eloRating;       // C# 서버 매칭용 ELO 점수
    private int winCount;        // 승리 횟수
    private int loseCount;       // 패배 횟;
    private int drawCount;       // 무승부 횟수
}
