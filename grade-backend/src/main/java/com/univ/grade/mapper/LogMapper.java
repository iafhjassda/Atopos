package com.univ.grade.mapper;

import com.univ.grade.entity.SysLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作日志 Mapper 接口
 */
public interface LogMapper {

    @Insert("""
            INSERT INTO sys_log(user_id, username, module, operation)
            VALUES(#{userId}, #{username}, #{module}, #{operation})
            """)
    int insert(SysLog log);

    @Select("SELECT * FROM sys_log ORDER BY id DESC LIMIT 20")
    List<SysLog> listRecent();
}
