package com.example.UnityChessApplication.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 대국 한 판의 기록. 결과와 함께 대국 전후 ELO, 기보(SAN)를 남겨서
 * 나중에 전적 조회나 다시 보기에 쓸 수 있게 한다.
 */
@Entity
@Table(name = "game_records")
@Getter @Setter
@NoArgsConstructor
public class GameRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "white_user_id", nullable = false)
    private String whiteUserId;

    @Column(name = "black_user_id", nullable = false)
    private String blackUserId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private GameResult result;

    // CHECKMATE, STALEMATE, RESIGN, OPPONENT_LEFT, FIFTY_MOVE, REPETITION, INSUFFICIENT_MATERIAL ...
    @Column(name = "end_reason", nullable = false, length = 40)
    private String endReason;

    @Column(name = "move_count", nullable = false)
    private int moveCount;

    // 기보: SAN을 공백으로 이은 문자열 (예: "e4 e5 Bc4 Nc6 Qh5 Nf6 Qxf7#")
    @Column(columnDefinition = "TEXT")
    private String moves;

    @Column(name = "white_elo_before", nullable = false)
    private int whiteEloBefore;

    @Column(name = "white_elo_after", nullable = false)
    private int whiteEloAfter;

    @Column(name = "black_elo_before", nullable = false)
    private int blackEloBefore;

    @Column(name = "black_elo_after", nullable = false)
    private int blackEloAfter;

    @Column(name = "played_at", nullable = false)
    private LocalDateTime playedAt = LocalDateTime.now();
}
