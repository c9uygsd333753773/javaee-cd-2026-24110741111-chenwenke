package com.sms.service;

import com.sms.entity.Score;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 成绩业务纯规则测试：不连接数据库，验证边界、加权 GPA、分布和 CSV 生成。
 */
class ScoreServiceTest {

    @Test
    void gpaPointCoversEveryScoreBandBoundary() {
        double[][] cases = {
                {100, 4.0}, {90, 4.0}, {89.99, 3.7}, {85, 3.7}, {84.99, 3.3},
                {82, 3.3}, {81.99, 3.0}, {78, 3.0}, {77.99, 2.7}, {75, 2.7},
                {74.99, 2.3}, {72, 2.3}, {71.99, 2.0}, {68, 2.0}, {67.99, 1.5},
                {64, 1.5}, {63.99, 1.0}, {60, 1.0}, {59.99, 0.0}, {0, 0.0}
        };
        for (double[] c : cases) {
            assertEquals(c[1], ScoreService.gpaPoint(c[0]), 0.0, "score=" + c[0]);
        }
    }

    @Test
    void validateScoreAcceptsInclusiveBoundariesAndLegalDecimals() {
        assertNull(ScoreService.validateScore(0.0));
        assertNull(ScoreService.validateScore(59.5));
        assertNull(ScoreService.validateScore(100.0));
    }

    @Test
    void validateScoreRejectsNullOutOfRangeAndNonFiniteValues() {
        assertEquals("成绩不能为空", ScoreService.validateScore(null));
        assertEquals("成绩必须在 0-100 之间", ScoreService.validateScore(-0.01));
        assertEquals("成绩必须在 0-100 之间", ScoreService.validateScore(100.01));
        // 修复 NaN/Infinity 绕过区间比较的边界：它们不是合法成绩。
        assertEquals("成绩必须在 0-100 之间", ScoreService.validateScore(Double.NaN));
        assertEquals("成绩必须在 0-100 之间", ScoreService.validateScore(Double.POSITIVE_INFINITY));
        assertEquals("成绩必须在 0-100 之间", ScoreService.validateScore(Double.NEGATIVE_INFINITY));
    }

    @Test
    void distributionUsesHalfOpenBucketsAtEveryBoundary() {
        ScoreService service = new ScoreService();
        List<Double> values = Arrays.asList(59.99, 60.0, 69.99, 70.0, 79.99, 80.0, 89.99, 90.0, 100.0, null);
        Map<String, Object> result = service.distribution(values);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> buckets = (List<Map<String, Object>>) result.get("distribution");

        assertEquals(5, buckets.size());
        int[] expectedCounts = {1, 2, 2, 2, 2};
        String[] expectedRanges = {"0-59", "60-69", "70-79", "80-89", "90-100"};
        for (int i = 0; i < expectedCounts.length; i++) {
            assertEquals(expectedRanges[i], buckets.get(i).get("range"));
            assertEquals(expectedCounts[i], buckets.get(i).get("count"));
        }
        // 当前契约：total 是传入列表长度（含被跳过的 null），不是非空成绩个数。
        assertEquals(10, result.get("total"));
    }

    @Test
    void distributionOfEmptyInputIsAllZero() {
        ScoreService service = new ScoreService();
        Map<String, Object> result = service.distribution(Arrays.asList());
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> buckets = (List<Map<String, Object>>) result.get("distribution");
        for (Map<String, Object> bucket : buckets) assertEquals(0, bucket.get("count"));
        assertEquals(0, result.get("total"));
    }

    @Test
    void summarizeGpaUsesCreditWeightedAverageAndWeightedGpa() {
        // 种子数据 student1：Java程序设计 92.0/4.0 学分；数据库原理 85.0/3.0 学分。
        Score java = score(92.0, 4.0);
        Score database = score(85.0, 3.0);
        Map<String, Object> result = ScoreService.summarizeGpa(Arrays.asList(java, database));

        // 加权平均 =(92×4+85×3)/(4+3)=623/7=89.00
        assertEquals(89.0, result.get("weightedAvg"));
        // GPA =(4.0×4+3.7×3)/7=27.1/7=3.871428...，四舍五入保留两位 =3.87
        assertEquals(3.87, result.get("gpa"));
        assertEquals(7.0, result.get("totalCredit"));
        assertEquals(2, result.get("courseCount"));
    }

    @Test
    void summarizeGpaSkipsMissingScoreOrCreditAndAvoidsDivideByZero() {
        Score missingScore = score(null, 4.0);
        Score missingCredit = score(90.0, null);
        Map<String, Object> result = ScoreService.summarizeGpa(Arrays.asList(missingScore, missingCredit));

        assertNull(result.get("weightedAvg"));
        assertNull(result.get("gpa"));
        assertEquals(0.0, result.get("totalCredit"));
        assertEquals(2, result.get("courseCount"));
    }

    @Test
    void summarizeGpaCountsFailedCourseInBothWeightedValues() {
        // 60 分绩点 1.0；40 分绩点 0.0。不及格课程仍计入加权分母与平均分。
        Score passed = score(60.0, 2.0);
        Score failed = score(40.0, 2.0);
        Map<String, Object> result = ScoreService.summarizeGpa(Arrays.asList(passed, failed));
        assertEquals(50.0, result.get("weightedAvg"));
        assertEquals(0.5, result.get("gpa"));
        assertEquals(4.0, result.get("totalCredit"));
    }

    @Test
    void summarizeGpaHandlesEmptyInput() {
        Map<String, Object> result = ScoreService.summarizeGpa(new ArrayList<>());
        assertNull(result.get("weightedAvg"));
        assertNull(result.get("gpa"));
        assertEquals(0.0, result.get("totalCredit"));
        assertEquals(0, result.get("courseCount"));
    }

    @Test
    void exportCsvWritesUtf8BomHeaderAndEmptyCells() {
        ScoreService service = new ScoreService();
        Score first = new Score();
        first.setStudentNo("2023001");
        first.setStudentName("李同学");
        first.setCourseId(1L);
        first.setScore(92.0);
        Score second = new Score();
        second.setStudentNo("2023002");
        second.setStudentName(null);
        second.setCourseId(2L);
        second.setScore(null);

        String expected = "\uFEFF学号,姓名,课程ID,成绩\n"
                + "2023001,李同学,1,92.0\n"
                + "2023002,,2,\n";
        assertEquals(expected, service.exportCsv(Arrays.asList(first, second)));
    }

    @Test
    void rankingSummaryReturnsOrderedListAndLocatesStudentPosition() {
        List<Map<String, Object>> ranking = new ArrayList<>();
        ranking.add(rankingRow(1L, "李同学", 92.0));
        ranking.add(rankingRow(2L, "陈同学", 85.5));
        ranking.add(rankingRow(3L, "赵同学", null));

        Map<String, Object> own = ScoreService.rankingSummary(ranking, 2L);
        assertEquals(2, own.get("rank"));
        assertEquals(3, own.get("total"));
        assertEquals(ranking, own.get("ranking"));

        Map<String, Object> absent = ScoreService.rankingSummary(ranking, 99L);
        assertEquals(0, absent.get("rank"));
        assertEquals(3, absent.get("total"));
    }

    @Test
    void rankingSummaryForTeacherViewOmitsPersonalRank() {
        List<Map<String, Object>> ranking = new ArrayList<>();
        ranking.add(rankingRow(1L, "李同学", 92.0));
        Map<String, Object> all = ScoreService.rankingSummary(ranking, null);
        assertFalse(all.containsKey("rank"));
        assertEquals(1, all.get("total"));
        assertTrue(((List<?>) all.get("ranking")).contains(ranking.get(0)));
        assertTrue(ScoreService.rankingSummary(new ArrayList<>(), null).get("ranking") instanceof List);
        assertEquals(0, ScoreService.rankingSummary(new ArrayList<>(), null).get("total"));
    }

    private static Score score(Double value, Double credit) {
        Score s = new Score();
        s.setScore(value);
        s.setCredit(credit);
        return s;
    }

    private static Map<String, Object> rankingRow(Long studentId, String name, Double avg) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("studentId", studentId);
        row.put("studentName", name);
        row.put("avgScore", avg);
        return row;
    }
}
