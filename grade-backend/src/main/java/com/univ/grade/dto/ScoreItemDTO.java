package com.univ.grade.dto;

/**
 * 单条成绩录入项
 */
public class ScoreItemDTO {

    /** 成绩记录ID */
    private Long scoreId;

    /** 平时成绩 */
    private Double usualScore;

    /** 期末成绩 */
    private Double examScore;

    /** 备注 */
    private String remark;

    public Long getScoreId() {
        return scoreId;
    }

    public void setScoreId(Long scoreId) {
        this.scoreId = scoreId;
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

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

}
