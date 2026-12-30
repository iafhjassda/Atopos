package com.univ.grade.mapper;

import com.univ.grade.entity.Notice;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 公告 Mapper 接口
 */
public interface NoticeMapper {

    @Select("""
            SELECT * FROM notice WHERE status=1
            AND (target_role='ALL' OR target_role=#{role})
            ORDER BY publish_time DESC
            """)
    List<Notice> listVisible(String role);

    @Select("SELECT * FROM notice ORDER BY publish_time DESC")
    List<Notice> listAll();

    @Select("SELECT * FROM notice WHERE id=#{id}")
    Notice findById(Long id);

    @Insert("""
            INSERT INTO notice(title, content, publisher_id, target_role, publish_time, status)
            VALUES(#{title}, #{content}, #{publisherId}, #{targetRole}, NOW(), #{status})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Notice notice);

    @Update("""
            UPDATE notice SET title=#{title}, content=#{content}, target_role=#{targetRole},
            status=#{status} WHERE id=#{id}
            """)
    int update(Notice notice);

    @Delete("DELETE FROM notice WHERE id=#{id}")
    int delete(Long id);
}

