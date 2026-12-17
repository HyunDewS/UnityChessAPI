package com.example.UnityChessApplication.controller;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.example.UnityChessApplication.dto.APIResponse;
import com.example.UnityChessApplication.dto.GameHistoryItem;
import com.example.UnityChessApplication.dto.GameResultRequest;
import com.example.UnityChessApplication.dto.GameResultResponse;
import com.example.UnityChessApplication.service.GameService;

import java.util.List;

/**
 * 대국 결과 API. C# 게임 서버만 호출한다(유니티 클라이언트는 Spring에 직접 접근하지 않음).
 * JWT 인증이 필요하고, 토큰 주인이 해당 대국의 참가자여야 한다.
 */
@RestController
@RequestMapping("/api/games")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;

    @PostMapping("/result")
    public ResponseEntity<APIResponse<?>> recordResult(@RequestBody GameResultRequest request) {
        String callerUserId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        try {
            GameResultResponse response = gameService.recordResult(request, callerUserId);
            return ResponseEntity.ok(APIResponse.success("대국 결과가 반영되었습니다.", response));
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(APIResponse.error(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(APIResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(APIResponse.error("대국 결과 반영 중 서버 오류가 발생했습니다."));
        }
    }

    /**
     * 내 최근 대국 목록. 토큰 주인의 기록만 돌려준다.
     */
    @GetMapping("/history")
    public ResponseEntity<APIResponse<?>> history(@RequestParam(name = "limit", defaultValue = "20") int limit) {
        String callerUserId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        try {
            List<GameHistoryItem> items = gameService.getHistory(callerUserId, limit);
            return ResponseEntity.ok(APIResponse.success("전적 조회 성공", items));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(APIResponse.error("전적 조회 중 서버 오류가 발생했습니다."));
        }
    }
}
