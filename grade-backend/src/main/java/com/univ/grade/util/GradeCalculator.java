package com.univ.grade.util;

/**
 * 成绩换算规则：总评 = 平时成绩 * 30% + 期末成绩 * 70%
 * 绩点按学校常见的分段制换算，等级用于界面展示
 */
public final class GradeCalculator {

    private GradeCalculator() {
    }

    public static double total(double usual, double exam) {
        return round(usual * 0.3 + exam * 0.7);
    }

    public static double point(double total) {
        if (total >= 90) return 4.0;
        if (total >= 85) return 3.7;
        if (total >= 82) return 3.3;
        if (total >= 78) return 3.0;
        if (total >= 75) return 2.7;
        if (total >= 72) return 2.3;
        if (total >= 68) return 2.0;
        if (total >= 64) return 1.5;
        if (total >= 60) return 1.0;
        return 0.0;
    }

    public static String level(double total) {
        if (total >= 90) return "优秀";
        if (total >= 80) return "良好";
        if (total >= 70) return "中等";
        if (total >= 60) return "及格";
        return "不及格";
    }

    public static double round(double value) {
        return Math.round(value * 10) / 10.0;
    }
}

