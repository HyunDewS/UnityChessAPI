package com.example.UnityChessApplication.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.UnityChessApplication.entity.User;

import jakarta.persistence.LockModeType;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // userId가 이미 DB에 있는지 확인하는 메서드
    boolean existsByUserId(String userId);

    boolean existsByNickname(String nickName);

    // 유저 아이디로 상세 정보 찾기 추가
    Optional<User> findByUserId(String userId);

    // 전적 화면에서 상대 닉네임을 한 번에 조회
    List<User> findByUserIdIn(Collection<String> userIds);

    // 대국 결과 반영용: 행을 잠그고 읽는다 (SELECT ... FOR UPDATE)
    // 같은 유저의 결과가 동시에 들어와도 ELO/전적 갱신이 서로 덮어쓰지 않게 한다
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.userId = :userId")
    Optional<User> findByUserIdForUpdate(@Param("userId") String userId);
}
