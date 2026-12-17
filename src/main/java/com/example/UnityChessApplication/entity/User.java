package com.example.UnityChessApplication.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table (name = "users")
@Getter @Setter
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private String userId;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String nickname;

    // 체스 PVP 핵심 전적 데이터
    @Column(name = "elo_rating", nullable = false)
    private int eloRating = 1200;

    @Column(name = "win_count", nullable = false)
    private int winCount = 0;

    @Column(name = "lose_count", nullable = false)
    private int loseCount = 0;

    @Column(name = "draw_count", nullable = false)
    private int drawCount = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
