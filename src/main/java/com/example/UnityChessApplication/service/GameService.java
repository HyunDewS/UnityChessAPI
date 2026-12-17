package com.example.UnityChessApplication.service;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.UnityChessApplication.dto.GameHistoryItem;
import com.example.UnityChessApplication.dto.GameResultRequest;
import com.example.UnityChessApplication.dto.GameResultResponse;
import com.example.UnityChessApplication.entity.GameRecord;
import com.example.UnityChessApplication.entity.GameResult;
import com.example.UnityChessApplication.entity.User;
import com.example.UnityChessApplication.repository.GameRecordRepository;
import com.example.UnityChessApplication.repository.UserRepository;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class GameService {

    private final UserRepository userRepository;
    private final GameRecordRepository gameRecordRepository;

    /**
     * 대국 결과를 반영한다: 승/패/무 카운트, ELO, 대국 기록을 한 트랜잭션으로 저장.
     *
     * @param callerUserId JWT의 주인. 대국 참가자만 결과를 올릴 수 있다.
     */
    @Transactional
    public GameResultResponse recordResult(GameResultRequest request, String callerUserId) {
        String whiteId = request.getWhiteUserId();
        String blackId = request.getBlackUserId();

        if (whiteId == null || blackId == null || whiteId.equals(blackId)) {
            throw new IllegalArgumentException("대국 참가자 정보가 올바르지 않습니다.");
        }
        if (!whiteId.equals(callerUserId) && !blackId.equals(callerUserId)) {
            throw new SecurityException("대국 참가자만 결과를 등록할 수 있습니다.");
        }

        GameResult result;
        try {
            result = GameResult.valueOf(request.getResult());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("알 수 없는 결과 값입니다: " + request.getResult());
        }

        // 두 유저 행을 잠그고 읽는다(동시에 다른 대국 결과가 들어와도 점수가 덮어써지지 않게).
        // 항상 아이디 순서로 잠가서 교착 상태를 피한다.
        boolean whiteFirst = whiteId.compareTo(blackId) < 0;
        User first = lockUser(whiteFirst ? whiteId : blackId);
        User second = lockUser(whiteFirst ? blackId : whiteId);
        User white = whiteFirst ? first : second;
        User black = whiteFirst ? second : first;

        int whiteBefore = white.getEloRating();
        int blackBefore = black.getEloRating();
        double whiteScore = result == GameResult.WHITE_WIN ? 1.0 : result == GameResult.BLACK_WIN ? 0.0 : 0.5;
        int[] after = EloCalculator.newRatings(whiteBefore, blackBefore, whiteScore);

        white.setEloRating(after[0]);
        black.setEloRating(after[1]);
        switch (result) {
            case WHITE_WIN -> {
                white.setWinCount(white.getWinCount() + 1);
                black.setLoseCount(black.getLoseCount() + 1);
            }
            case BLACK_WIN -> {
                black.setWinCount(black.getWinCount() + 1);
                white.setLoseCount(white.getLoseCount() + 1);
            }
            case DRAW -> {
                white.setDrawCount(white.getDrawCount() + 1);
                black.setDrawCount(black.getDrawCount() + 1);
            }
        }

        String moves = request.getMoves() == null ? "" : request.getMoves().trim();
        GameRecord record = new GameRecord();
        record.setWhiteUserId(whiteId);
        record.setBlackUserId(blackId);
        record.setResult(result);
        record.setEndReason(request.getEndReason() == null ? "UNKNOWN" : request.getEndReason());
        record.setMoves(moves);
        record.setMoveCount(moves.isEmpty() ? 0 : moves.split("\\s+").length);
        record.setWhiteEloBefore(whiteBefore);
        record.setWhiteEloAfter(after[0]);
        record.setBlackEloBefore(blackBefore);
        record.setBlackEloAfter(after[1]);
        gameRecordRepository.save(record);
        // User는 영속 상태라 트랜잭션이 끝날 때 변경 내용이 자동 저장된다(dirty checking)

        return GameResultResponse.builder()
                .gameId(record.getId())
                .white(toPlayerResult(white, whiteBefore))
                .black(toPlayerResult(black, blackBefore))
                .build();
    }

    private static final DateTimeFormatter PLAYED_AT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final int MAX_HISTORY = 50;

    /**
     * 내 최근 대국 목록 (최신순). 상대 닉네임은 한 번의 조회로 모아서 붙인다.
     */
    @Transactional(readOnly = true)
    public List<GameHistoryItem> getHistory(String userId, int limit) {
        int size = Math.max(1, Math.min(limit, MAX_HISTORY));
        List<GameRecord> records = gameRecordRepository
                .findByWhiteUserIdOrBlackUserIdOrderByPlayedAtDesc(userId, userId, PageRequest.of(0, size));

        Set<String> opponentIds = new HashSet<>();
        for (GameRecord r : records) {
            opponentIds.add(userId.equals(r.getWhiteUserId()) ? r.getBlackUserId() : r.getWhiteUserId());
        }
        Map<String, String> nicknames = new HashMap<>();
        for (User u : userRepository.findByUserIdIn(opponentIds)) {
            nicknames.put(u.getUserId(), u.getNickname());
        }

        return records.stream().map(r -> {
            boolean amWhite = userId.equals(r.getWhiteUserId());
            String opponentId = amWhite ? r.getBlackUserId() : r.getWhiteUserId();
            String outcome = r.getResult() == GameResult.DRAW ? "DRAW"
                    : (r.getResult() == GameResult.WHITE_WIN) == amWhite ? "WIN" : "LOSE";
            return GameHistoryItem.builder()
                    .gameId(r.getId())
                    .opponentUserId(opponentId)
                    .opponentNickname(nicknames.getOrDefault(opponentId, opponentId))
                    .myColor(amWhite ? "WHITE" : "BLACK")
                    .outcome(outcome)
                    .endReason(r.getEndReason())
                    .eloBefore(amWhite ? r.getWhiteEloBefore() : r.getBlackEloBefore())
                    .eloAfter(amWhite ? r.getWhiteEloAfter() : r.getBlackEloAfter())
                    .playedAt(r.getPlayedAt() == null ? "" : r.getPlayedAt().format(PLAYED_AT_FORMAT))
                    .moves(r.getMoves() == null ? "" : r.getMoves())
                    .build();
        }).toList();
    }

    private User lockUser(String userId) {
        return userRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다: " + userId));
    }

    private GameResultResponse.PlayerResult toPlayerResult(User user, int eloBefore) {
        return GameResultResponse.PlayerResult.builder()
                .userId(user.getUserId())
                .eloBefore(eloBefore)
                .eloAfter(user.getEloRating())
                .eloChange(user.getEloRating() - eloBefore)
                .winCount(user.getWinCount())
                .loseCount(user.getLoseCount())
                .drawCount(user.getDrawCount())
                .build();
    }
}
