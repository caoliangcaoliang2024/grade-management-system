package com.jxust.grade.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 课程 / 学期 / 教学班请求参数
 */
public class CourseDto {

    public record CourseSave(
            Long id,
            @NotBlank(message = "课程编号不能为空") String courseNo,
            @NotBlank(message = "课程名称不能为空") String name,
            @NotNull(message = "学分不能为空")
            @DecimalMin(value = "0.5", message = "学分须在0.5-10之间")
            @DecimalMax(value = "10.0", message = "学分须在0.5-10之间") BigDecimal credit,
            @NotNull(message = "学时不能为空") @Min(value = 8, message = "学时不能少于8") Integer hours,
            @NotBlank(message = "课程性质不能为空") String courseType,
            @NotNull(message = "开课学院不能为空") Long collegeId,
            String examType,
            String description,
            Integer status) {
    }

    public record SemesterSave(
            Long id,
            @NotBlank(message = "学期编码不能为空") String code,
            @NotBlank(message = "学期名称不能为空") String name,
            @NotNull(message = "开学日期不能为空") LocalDate startDate,
            @NotNull(message = "结束日期不能为空") LocalDate endDate) {
    }

    public record TeachingClassSave(
            Long id,
            @NotNull(message = "课程不能为空") Long courseId,
            @NotNull(message = "授课教师不能为空") Long teacherId,
            @NotNull(message = "开课学期不能为空") Long semesterId,
            String className,
            @NotNull(message = "容量不能为空") @Min(value = 1, message = "容量至少为1")
            @Max(value = 500, message = "容量不能超过500") Integer capacity,
            @NotNull(message = "上课星期不能为空") @Min(1) @Max(7) Integer scheduleDay,
            @NotNull(message = "开始节次不能为空") @Min(1) @Max(12) Integer startSection,
            @NotNull(message = "结束节次不能为空") @Min(1) @Max(12) Integer endSection,
            @Min(1) @Max(20) Integer startWeek,
            @Min(1) @Max(20) Integer endWeek,
            String location,
            Integer status) {
    }
}