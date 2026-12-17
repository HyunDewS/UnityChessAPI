package com.example.UnityChessApplication.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 결과 반영 후 두 선수의 바뀐 전적과 ELO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameResultResponse {
    private Long gameId;
    private PlayerResult white;
    private PlayerResult black;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlayerResult {
        private String userId;
        private int eloBefore;
        private int eloAfter;
        private int eloChange;
        private int winCount;
        private int loseCount;
        private int drawCount;
    }
}
