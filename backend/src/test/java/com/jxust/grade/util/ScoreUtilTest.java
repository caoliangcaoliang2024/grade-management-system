package com.jxust.grade.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 成绩计算工具单元测试
 */
class ScoreUtilTest {

    @Test
    void testCalcTotal() {
        // 80 * 0.3 + 90 * 0.7 = 24 + 63 = 87.0
        assertEquals(new BigDecimal("87.0"), ScoreUtil.calcTotal(new BigDecimal("80"), new BigDecimal("90")));
        // 59 * 0.3 + 60 * 0.7 = 17.7 + 42 = 59.7
        assertEquals(new BigDecimal("59.7"), ScoreUtil.calcTotal(new BigDecimal("59"), new BigDecimal("60")));
        assertNull(ScoreUtil.calcTotal(null, new BigDecimal("80")));
        assertNull(ScoreUtil.calcTotal(new BigDecimal("80"), null));
    }

    @Test
    void testCalcGradePoint() {
        // 60 -> 1.0; 75 -> 2.5; 90 -> 4.0; 100 -> 5.0
        assertEquals(new BigDecimal("1.0"), ScoreUtil.calcGradePoint(new BigDecimal("60.0")));
        assertEquals(new BigDecimal("2.5"), ScoreUtil.calcGradePoint(new BigDecimal("75.0")));
        assertEquals(new BigDecimal("4.0"), ScoreUtil.calcGradePoint(new BigDecimal("90.0")));
        assertEquals(new BigDecimal("5.0"), ScoreUtil.calcGradePoint(new BigDecimal("100.0")));
        // 不及格绩点为 0
        assertEquals(new BigDecimal("0.0"), ScoreUtil.calcGradePoint(new BigDecimal("59.9")));
        assertNull(ScoreUtil.calcGradePoint(null));
    }

    @Test
    void testScheduleConflict() {
        // 同一天、节次重叠、周次重叠 -> 冲突
        assertTrue(ScoreUtil.isConflict(1, 3, 4, 1, 16, 1, 4, 5, 1, 16));
        // 不同天 -> 不冲突
        assertFalse(ScoreUtil.isConflict(1, 3, 4, 1, 16, 2, 3, 4, 1, 16));
        // 同一天但节次不重叠 -> 不冲突
        assertFalse(ScoreUtil.isConflict(1, 1, 2, 1, 16, 1, 3, 4, 1, 16));
        // 同一天节次重叠但周次不重叠 -> 不冲突
        assertFalse(ScoreUtil.isConflict(1, 3, 4, 1, 8, 1, 3, 4, 9, 16));
    }

    @Test
    void testScheduleText() {
        assertEquals("第1-16周 周一 第3-4节", ScoreUtil.scheduleText(1, 3, 4, 1, 16));
        assertEquals("", ScoreUtil.scheduleText(null, 3, 4, 1, 16));
    }
}