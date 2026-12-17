package com.example.UnityChessApplication.service;

/**
 * ELO 레이팅 계산 (Spring에 의존하지 않는 순수 계산이라 단독으로 테스트할 수 있다).
 *
 * 기대 승률 E = 1 / (1 + 10^((상대 - 나) / 400))
 * 변동량   Δ = round(K × (실제 점수 - E))   실제 점수: 승 1, 무 0.5, 패 0
 * 백이 얻은 만큼 흑이 잃도록(합이 0) 흑의 변동은 -Δ로 둔다.
 */
public final class EloCalculator {

    public static final int K_FACTOR = 32;
    public static final int MIN_RATING = 100;

    private EloCalculator() { }

    public static double expectedScore(int rating, int opponentRating) {
        return 1.0 / (1.0 + Math.pow(10.0, (opponentRating - rating) / 400.0));
    }

    /**
     * @param whiteScore 백의 실제 점수 (1.0 승, 0.5 무, 0.0 패)
     * @return [백 새 점수, 흑 새 점수]
     */
    public static int[] newRatings(int whiteRating, int blackRating, double whiteScore) {
        double expected = expectedScore(whiteRating, blackRating);
        int delta = (int) Math.round(K_FACTOR * (whiteScore - expected));
        return new int[] {
            Math.max(MIN_RATING, whiteRating + delta),
            Math.max(MIN_RATING, blackRating - delta)
        };
    }
}
