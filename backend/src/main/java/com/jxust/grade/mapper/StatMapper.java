package com.jxust.grade.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 统计分析 Mapper
 */
public interface StatMapper {

    Map<String, Object> overviewCounts();

    Map<String, Object> scoreOverview(@Param("semesterId") Long semesterId);

    List<Map<String, Object>> collegeStats(@Param("semesterId") Long semesterId);

    List<Map<String, Object>> scoreDistribution(@Param("semesterId") Long semesterId);

    List<Map<String, Object>> semesterTrend();

    List<Map<String, Object>> topCourses(@Param("limit") int limit);

    List<Map<String, Object>> tcScoreDistribution(Long teachingClassId);

    Map<String, Object> tcScoreSummary(Long teachingClassId);

    Map<String, Object> teacherOverview(Long teacherId);

    List<Map<String, Object>> studentSemesterStats(Long studentId);

    Map<String, Object> studentOverall(Long studentId);

    Long studentRankInClass(@Param("studentId") Long studentId, @Param("classId") Long classId);

    Long classStudentCount(Long classId);
}