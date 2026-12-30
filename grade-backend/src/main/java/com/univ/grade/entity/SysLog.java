package com.univ.grade.entity;

/**
 * 操作日志表
 */
public class SysLog {

    /** 主键ID */
    private Long id;

    /** 操作人账号ID */
    private Long userId;

    /** 操作人账号 */
    private String username;

    /** 业务模块 */
    private String module;

    /** 操作描述 */
    private String operation;

    /** 操作时间 */
    private String createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

}
