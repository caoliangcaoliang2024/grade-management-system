package com.jxust.grade.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 认证相关请求参数
 */
public class AuthDto {

    public record Login(
            @NotBlank(message = "用户名不能为空") String username,
            @NotBlank(message = "密码不能为空") String password) {
    }

    public record ChangePassword(
            @NotBlank(message = "原密码不能为空") String oldPassword,
            @NotBlank(message = "新密码不能为空")
            @Size(min = 6, max = 20, message = "新密码长度须为6-20位") String newPassword) {
    }

    public record UpdateProfile(
            String phone,
            @Email(message = "邮箱格式不正确") String email) {
    }
}