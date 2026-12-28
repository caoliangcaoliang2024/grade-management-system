package com.jxust.grade.security;

/**
 * 当前登录用户信息（从 JWT 解析而来）
 */
public class LoginUser {

    private Long userId;
    private String username;
    private String realName;
    private String role;
    /** 角色扩展ID：教师为 teacher.id，学生为 student.id，管理员为 null */
    private Long refId;

    public LoginUser() {
    }

    public LoginUser(Long userId, String username, String realName, String role, Long refId) {
        this.userId = userId;
        this.username = username;
        this.realName = realName;
        this.role = role;
        this.refId = refId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Long getRefId() {
        return refId;
    }

    public void setRefId(Long refId) {
        this.refId = refId;
    }
}