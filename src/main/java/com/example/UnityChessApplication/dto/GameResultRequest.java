package com.example.UnityChessApplication.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * C# 게임 서버가 대국 종료 시 보내는 결과
 */
@Data
@NoArgsConstructor
public class GameResultRequest {
    private String whiteUserId;
    private String blackUserId;
    private String result;     // WHITE_WIN, BLACK_WIN, DRAW
    private String endReason;  // CHECKMATE, RESIGN, OPPONENT_LEFT ...
    private String moves;      // SAN 기보 (공백 구분)
}
