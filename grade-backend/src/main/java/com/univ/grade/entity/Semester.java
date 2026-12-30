package com.univ.grade.entity;

/**
 * 学期表
 */
public class Semester {

    /** 主键ID */
    private Long id;

    /** 学期名称，如 2025-2026学年第二学期 */
    private String semesterName;

    /** 学期开始日期 */
    private String startDate;

    /** 学期结束日期 */
    private String endDate;

    /** 是否当前学期：1是 0否 */
    private Integer isCurrent;

    /** 创建时间 */
    private String createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSemesterName() {
        return semesterName;
    }

    public void setSemesterName(String semesterName) {
        this.semesterName = semesterName;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public Integer getIsCurrent() {
        return isCurrent;
    }

    public void setIsCurrent(Integer isCurrent) {
        this.isCurrent = isCurrent;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

}
