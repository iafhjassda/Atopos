package com.univ.grade.entity;

/**
 * 成绩（选课）记录表
 */
public class Score {

    /** 主键ID */
    private Long id;

    /** 学生ID */
    private Long studentId;

    /** 教学班ID */
    private Long teachingClassId;

    /** 平时成绩 */
    private Double usualScore;

    /** 期末成绩 */
    private Double examScore;

    /** 总评成绩 */
    private Double totalScore;

    /** 课程绩点 */
    private Double gradePoint;

    /** 等级：优秀/良好/中等/及格/不及格 */
    private String levelName;

    /** 是否重修：1是 0否 */
    private Integer retake;

    /** 状态：未录入/已录入/已提交/已发布 */
    private String status;

    /** 备注 */
    private String remark;

    /** 成绩提交时间 */
    private String submitTime;

    /** 创建时间 */
    private String createTime;

    /** 更新时间 */
    private String updateTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getTeachingClassId() {
        return teachingClassId;
    }

    public void setTeachingClassId(Long teachingClassId) {
        this.teachingClassId = teachingClassId;
    }

    public Double getUsualScore() {
        return usualScore;
    }

    public void setUsualScore(Double usualScore) {
        this.usualScore = usualScore;
    }

    public Double getExamScore() {
        return examScore;
    }

    public void setExamScore(Double examScore) {
        this.examScore = examScore;
    }

    public Double getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(Double totalScore) {
        this.totalScore = totalScore;
    }

    public Double getGradePoint() {
        return gradePoint;
    }

    public void setGradePoint(Double gradePoint) {
        this.gradePoint = gradePoint;
    }

    public String getLevelName() {
        return levelName;
    }

    public void setLevelName(String levelName) {
        this.levelName = levelName;
    }

    public Integer getRetake() {
        return retake;
    }

    public void setRetake(Integer retake) {
        this.retake = retake;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getSubmitTime() {
        return submitTime;
    }

    public void setSubmitTime(String submitTime) {
        this.submitTime = submitTime;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }

}
