package com.univ.grade.vo;

/**
 * 教师列表展示对象
 */
public class TeacherVO {

    /** ID */
    private Long id;

    /** 工号 */
    private String teacherNo;

    /** 姓名 */
    private String name;

    /** 性别 */
    private String gender;

    /** 职称 */
    private String title;

    /** 所属单位 */
    private String department;

    /** 联系电话 */
    private String phone;

    /** 状态 */
    private Integer status;

    /** 登录账号 */
    private String username;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTeacherNo() {
        return teacherNo;
    }

    public void setTeacherNo(String teacherNo) {
        this.teacherNo = teacherNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

}
