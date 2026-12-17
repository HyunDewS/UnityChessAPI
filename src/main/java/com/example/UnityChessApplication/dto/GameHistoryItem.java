package com.example.UnityChessApplication.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 전적 목록의 한 줄 (조회한 사람 입장에서 본 결과)
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameHistoryItem {
    private Long gameId;
    private String opponentUserId;
    private String opponentNickname;
    private String myColor;    // WHITE, BLACK
    private String outcome;    // WIN, LOSE, DRAW
    private String endReason;  // CHECKMATE, RESIGN, TIMEOUT ...
    private int eloBefore;
    private int eloAfter;
    private String playedAt;   // yyyy-MM-dd HH:mm
    private String moves;      // SAN 기보 (다시 보기용)
}
