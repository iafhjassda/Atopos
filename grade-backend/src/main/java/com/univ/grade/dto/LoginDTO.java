package com.univ.grade.dto;

/**
 * 登录请求参数
 */
public class LoginDTO {

    /** 登录账号 */
    private String username;

    /** 登录密码 */
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

}
