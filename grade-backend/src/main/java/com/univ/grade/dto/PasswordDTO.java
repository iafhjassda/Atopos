package com.univ.grade.dto;

/**
 * 修改密码请求参数
 */
public class PasswordDTO {

    /** 原密码 */
    private String oldPassword;

    /** 新密码 */
    private String newPassword;

    public String getOldPassword() {
        return oldPassword;
    }

    public void setOldPassword(String oldPassword) {
        this.oldPassword = oldPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

}
