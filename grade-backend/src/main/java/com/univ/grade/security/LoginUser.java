package com.univ.grade.security;

/**
 * 登录用户上下文信息
 */
public class LoginUser {

    private Long userId;
    private String username;
    private String realName;
    private String role;
    /** 关联的学生ID或教师ID，管理员为 null */
    private Long relatedId;

    public LoginUser() {
    }

    public LoginUser(Long userId, String username, String realName, String role, Long relatedId) {
        this.userId = userId;
        this.username = username;
        this.realName = realName;
        this.role = role;
        this.relatedId = relatedId;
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

    public Long getRelatedId() {
        return relatedId;
    }

    public void setRelatedId(Long relatedId) {
        this.relatedId = relatedId;
    }
}

