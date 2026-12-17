package com.example.UnityChessApplication.controller;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.example.UnityChessApplication.dto.APIResponse;
import com.example.UnityChessApplication.dto.LoginRequest;
import com.example.UnityChessApplication.dto.LoginResponse;
import com.example.UnityChessApplication.dto.LogoutRequest;
import com.example.UnityChessApplication.dto.UserDto;
import com.example.UnityChessApplication.service.UserService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/signup")
    public ResponseEntity<APIResponse<?>> signUp(@RequestBody UserDto userDto) {
        try {
            userService.registerUser(userDto);
            // 성공 시 JSON 응답
            return ResponseEntity.ok(
                APIResponse.success("회원가입이 완료되었습니다.", null)
            );
        } catch (IllegalStateException e) {
            // 중복 아이디 등 비즈니스 로직 예외 발생 시
            return ResponseEntity.badRequest().body(
                APIResponse.error(e.getMessage())
            );
        } catch (Exception e) {
            // 그 외 서버 에러
            return ResponseEntity.internalServerError().body(
                APIResponse.error("서버 내부 오류가 발생했습니다.")
            );
        }
    }

    @PostMapping("/login")
    public ResponseEntity<APIResponse<?>> login(@RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse loginResponse = userService.login(loginRequest);

            return ResponseEntity.ok(APIResponse.success("로그인 성공!", loginResponse));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(APIResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<APIResponse<?>> logout(@RequestBody LogoutRequest logoutRequest) {
        try {
            // 서비스 단에서 유저 상태를 오프라인으로 바꾸거나 토큰 만료 처리
            userService.logoutUser(logoutRequest.getUserId());
            return ResponseEntity.ok(APIResponse.success("로그아웃 성공!", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(APIResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<APIResponse<?>> getMyInfo() {
        // SecurityContextHolder에서 현재 로그인한 유저의 ID를 가져옴
        String currentUserId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        
        return ResponseEntity.ok(APIResponse.success("내 정보 조회 성공", currentUserId));
}
}