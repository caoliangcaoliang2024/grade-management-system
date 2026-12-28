package com.jxust.grade.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 成绩计算工具
 * <p>总评成绩 = 平时成绩 × 30% + 期末成绩 × 70%</p>
 * <p>绩点（5 分制）：总评 ≥ 60 时 绩点 = 总评 / 10 - 5，否则为 0</p>
 */
public final class ScoreUtil {

    public static final BigDecimal USUAL_WEIGHT = new BigDecimal("0.3");
    public static final BigDecimal EXAM_WEIGHT = new BigDecimal("0.7");

    private ScoreUtil() {
    }

    public static BigDecimal calcTotal(BigDecimal usual, BigDecimal exam) {
        if (usual == null || exam == null) {
            return null;
        }
        return usual.multiply(USUAL_WEIGHT).add(exam.multiply(EXAM_WEIGHT))
                .setScale(1, RoundingMode.HALF_UP);
    }

    public static BigDecimal calcGradePoint(BigDecimal total) {
        if (total == null) {
            return null;
        }
        if (total.compareTo(new BigDecimal("60")) < 0) {
            return BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP);
        }
        BigDecimal gp = total.divide(BigDecimal.TEN, 4, RoundingMode.HALF_UP)
                .subtract(new BigDecimal("5"));
        if (gp.compareTo(new BigDecimal("5.0")) > 0) {
            gp = new BigDecimal("5.0");
        }
        return gp.setScale(1, RoundingMode.HALF_UP);
    }

    /**
     * 判断两个上课时间是否冲突（同一天、周次重叠且节次重叠）
     */
    public static boolean isConflict(int day1, int s1, int e1, int w1, int w2,
                                     int day2, int s2, int e2, int ow1, int ow2) {
        if (day1 != day2) {
            return false;
        }
        boolean weekOverlap = !(w2 < ow1 || w1 > ow2);
        boolean sectionOverlap = !(e1 < s2 || s1 > e2);
        return weekOverlap && sectionOverlap;
    }

    public static String scheduleText(Integer day, Integer startSection, Integer endSection,
                                      Integer startWeek, Integer endWeek) {
        String[] days = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        if (day == null || day < 1 || day > 7) {
            return "";
        }
        String week = (startWeek == null ? 1 : startWeek) + "-" + (endWeek == null ? 16 : endWeek) + "周";
        return "第" + week + " " + days[day] + " 第" + startSection + "-" + endSection + "节";
    }
}