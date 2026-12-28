package com.jxust.grade.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

/**
 * 成绩录入 / 审核 / 选课请求参数
 */
public class ScoreDto {

    public record ScoreItem(
            Long scoreId,
            Long enrollmentId,
            @DecimalMin(value = "0", message = "平时成绩须在0-100之间")
            @DecimalMax(value = "100", message = "平时成绩须在0-100之间") BigDecimal usualScore,
            @DecimalMin(value = "0", message = "期末成绩须在0-100之间")
            @DecimalMax(value = "100", message = "期末成绩须在0-100之间") BigDecimal examScore) {
    }

    public record ScoreSave(
            @NotNull(message = "教学班不能为空") Long teachingClassId,
            @NotEmpty(message = "成绩数据不能为空") @Valid List<ScoreItem> items) {
    }

    public record AuditRequest(
            @NotEmpty(message = "请选择要审核的成绩") List<Long> scoreIds,
            @NotNull(message = "审核结果不能为空") Boolean approve,
            String remark) {
    }

    public record RejectRequest(
            @NotBlank(message = "驳回原因不能为空") String remark) {
    }

    public record EnrollRequest(
            @NotNull(message = "教学班不能为空") Long teachingClassId) {
    }
}