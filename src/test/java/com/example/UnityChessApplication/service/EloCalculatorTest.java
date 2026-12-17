package com.example.UnityChessApplication.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * ELO 계산 단위 테스트 (Spring 컨텍스트 없이 실행)
 */
class EloCalculatorTest {

    @Test
    void 동점이면_이긴쪽이_16점_얻는다() {
        assertArrayEquals(new int[] {1216, 1184}, EloCalculator.newRatings(1200, 1200, 1.0));
        assertArrayEquals(new int[] {1184, 1216}, EloCalculator.newRatings(1200, 1200, 0.0));
    }

    @Test
    void 동점_무승부는_변동없음() {
        assertArrayEquals(new int[] {1200, 1200}, EloCalculator.newRatings(1200, 1200, 0.5));
    }

    @Test
    void 하수가_고수를_이기면_크게_오른다() {
        assertArrayEquals(new int[] {1229, 1571}, EloCalculator.newRatings(1200, 1600, 1.0));
        assertArrayEquals(new int[] {1603, 1197}, EloCalculator.newRatings(1600, 1200, 1.0));
    }

    @Test
    void 두_선수_점수의_합은_보존된다() {
        int[] r = EloCalculator.newRatings(1450, 1310, 0.0);
        assertEquals(1450 + 1310, r[0] + r[1]);
    }

    @Test
    void 최저점수_아래로_내려가지_않는다() {
        assertEquals(EloCalculator.MIN_RATING, EloCalculator.newRatings(100, 100, 0.0)[0]);
    }
}
