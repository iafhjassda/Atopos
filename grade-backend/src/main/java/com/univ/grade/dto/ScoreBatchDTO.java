package com.univ.grade.dto;

/**
 * 批量成绩录入请求
 */
public class ScoreBatchDTO {

    /** 成绩录入项列表 */
    private java.util.List<ScoreItemDTO> items;

    public java.util.List<ScoreItemDTO> getItems() {
        return items;
    }

    public void setItems(java.util.List<ScoreItemDTO> items) {
        this.items = items;
    }

}
