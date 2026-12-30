package com.univ.grade.mapper;

import com.univ.grade.entity.Clazz;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 行政班级 Mapper 接口
 */
public interface ClazzMapper {

    @Select("""
            <script>
            SELECT c.*, m.major_name FROM clazz c LEFT JOIN major m ON c.major_id=m.id
            <where>
              <if test="keyword != null and keyword != ''">
                AND (c.class_name LIKE CONCAT('%', #{keyword}, '%') OR c.class_code LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="majorId != null"> AND c.major_id=#{majorId} </if>
              <if test="grade != null and grade != ''"> AND c.grade=#{grade} </if>
            </where>
            ORDER BY c.class_code LIMIT #{offset}, #{size}
            </script>
            """)
    List<Clazz> page(@Param("keyword") String keyword, @Param("majorId") Long majorId,
                     @Param("grade") String grade, @Param("offset") int offset, @Param("size") int size);

    @Select("""
            <script>
            SELECT COUNT(*) FROM clazz c
            <where>
              <if test="keyword != null and keyword != ''">
                AND (c.class_name LIKE CONCAT('%', #{keyword}, '%') OR c.class_code LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="majorId != null"> AND c.major_id=#{majorId} </if>
              <if test="grade != null and grade != ''"> AND c.grade=#{grade} </if>
            </where>
            </script>
            """)
    long count(@Param("keyword") String keyword, @Param("majorId") Long majorId, @Param("grade") String grade);

    @Select("SELECT * FROM clazz ORDER BY class_code")
    List<Clazz> listAll();

    @Select("SELECT * FROM clazz WHERE id=#{id}")
    Clazz findById(Long id);

    @Select("SELECT COUNT(*) FROM clazz WHERE class_code=#{code}")
    int countByCode(String code);

    @Insert("""
            INSERT INTO clazz(class_code, class_name, major_id, grade, head_teacher)
            VALUES(#{classCode}, #{className}, #{majorId}, #{grade}, #{headTeacher})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Clazz clazz);

    @Update("""
            UPDATE clazz SET class_code=#{classCode}, class_name=#{className}, major_id=#{majorId},
            grade=#{grade}, head_teacher=#{headTeacher} WHERE id=#{id}
            """)
    int update(Clazz clazz);

    @Delete("DELETE FROM clazz WHERE id=#{id}")
    int delete(Long id);

    @Select("SELECT COUNT(*) FROM student WHERE class_id=#{id}")
    int countStudents(Long id);
}

