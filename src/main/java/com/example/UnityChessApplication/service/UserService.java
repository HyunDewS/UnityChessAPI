package com.example.UnityChessApplication.service;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.UnityChessApplication.config.JwtTokenProvider;
import com.example.UnityChessApplication.dto.LoginRequest;
import com.example.UnityChessApplication.dto.LoginResponse;
import com.example.UnityChessApplication.dto.UserDto;
import com.example.UnityChessApplication.entity.User;
import com.example.UnityChessApplication.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider; // 주입 추가

    @Transactional
    public void registerUser(UserDto userDto) {
        // ID 중복확인
        if (userRepository.existsByUserId(userDto.getUserId())) {
            throw new IllegalStateException("이미 사용 중인 아이디입니다.");
        }
        
        // NickName 중복확인
        if (userRepository.existsByNickname(userDto.getNickname())) {
            throw new IllegalStateException("이미 사용 중인 닉네임입니다.");
        }

        User user = new User();
        user.setUserId(userDto.getUserId());
        String encodedPassword = passwordEncoder.encode(userDto.getPassword());
        user.setPassword(encodedPassword);
        user.setNickname(userDto.getNickname());

        // 오직 체스 PVP를 위한 순수 핵심 스펙 데이터 강제 초기화
        user.setEloRating(1200);  // 모든 유저는 공평하게 1200점으로 시작
        user.setWinCount(0);     // 0승
        user.setLoseCount(0);    // 0패
        user.setDrawCount(0);    // 0무

        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest loginRequest) { // 반환 타입을 String(토큰)으로 변경
        // DB에서 유저 ID 조회
        User user = userRepository.findByUserId(loginRequest.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 아이디입니다."));
        
        // 패스워드 확인 : BCrypt 암호화 비교
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }

        // 로그인 성공 시 토큰 생성 및 반환
        String token = jwtTokenProvider.createToken(user.getUserId());

        // 전적 데이터와 토큰을 한방에 묶어서 DTO로 조립 후 리턴
        return LoginResponse.builder()
                .token(token)
                .nickname(user.getNickname())
                .eloRating(user.getEloRating())
                .winCount(user.getWinCount())
                .loseCount(user.getLoseCount())
                .drawCount(user.getDrawCount())
                .build();
    }

    @Transactional
    public void logoutUser(String userId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
                
        // 만약 온라인/오프라인 상태 필드를 다룬다면 이곳에서 수정
        // user.setOnline(false);
        // userRepository.save(user);
        
        System.out.println("유저 오프라인 처리 완료: " + userId);
    }
}
