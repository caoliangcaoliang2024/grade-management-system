package com.jxust.grade.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 学生 / 教师管理请求参数
 */
public class UserDto {

    public record StudentSave(
            Long id,
            @NotBlank(message = "学号不能为空") String studentNo,
            @NotBlank(message = "姓名不能为空") String name,
            String gender,
            @NotNull(message = "所属班级不能为空") Long classId,
            String phone,
            @Email(message = "邮箱格式不正确") String email,
            Integer status) {
    }

    public record TeacherSave(
            Long id,
            @NotBlank(message = "工号不能为空") String teacherNo,
            @NotBlank(message = "姓名不能为空") String name,
            String gender,
            String title,
            @NotNull(message = "所属学院不能为空") Long collegeId,
            String phone,
            @Email(message = "邮箱格式不正确") String email,
            Integer status) {
    }

    public record ResetPassword(
            @NotBlank(message = "新密码不能为空")
            @Size(min = 6, max = 20, message = "密码长度须为6-20位") String newPassword) {
    }
}