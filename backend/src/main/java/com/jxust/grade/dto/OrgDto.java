package com.jxust.grade.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 组织架构（学院 / 专业 / 班级）请求参数
 */
public class OrgDto {

    public record CollegeSave(
            Long id,
            @NotBlank(message = "学院代码不能为空") String code,
            @NotBlank(message = "学院名称不能为空") String name,
            String dean,
            String phone) {
    }

    public record MajorSave(
            Long id,
            @NotNull(message = "所属学院不能为空") Long collegeId,
            @NotBlank(message = "专业代码不能为空") String code,
            @NotBlank(message = "专业名称不能为空") String name,
            String degree,
            @Min(value = 2, message = "学制不合法") @Max(value = 8, message = "学制不合法") Integer duration) {
    }

    public record ClassSave(
            Long id,
            @NotNull(message = "所属专业不能为空") Long majorId,
            @NotNull(message = "入学年级不能为空") @Min(2000) @Max(2100) Integer grade,
            @NotBlank(message = "班级名称不能为空") String name,
            Long counselorId) {
    }
}