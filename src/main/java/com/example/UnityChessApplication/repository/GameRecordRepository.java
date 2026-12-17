package com.example.UnityChessApplication.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.UnityChessApplication.entity.GameRecord;

import java.util.List;

@Repository
public interface GameRecordRepository extends JpaRepository<GameRecord, Long> {

    // 내가 백 또는 흑으로 둔 대국을 최근 순으로 (개수는 Pageable로 제한)
    List<GameRecord> findByWhiteUserIdOrBlackUserIdOrderByPlayedAtDesc(String whiteUserId, String blackUserId, Pageable pageable);
}
