package com.univ.grade.mapper;

import com.univ.grade.entity.Major;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 专业 Mapper 接口
 */
public interface MajorMapper {

    @Select("""
            <script>
            SELECT * FROM major
            <where>
              <if test="keyword != null and keyword != ''">
                AND (major_name LIKE CONCAT('%', #{keyword}, '%') OR major_code LIKE CONCAT('%', #{keyword}, '%'))
              </if>
            </where>
            ORDER BY major_code LIMIT #{offset}, #{size}
            </script>
            """)
    List<Major> page(@Param("keyword") String keyword, @Param("offset") int offset, @Param("size") int size);

    @Select("""
            <script>
            SELECT COUNT(*) FROM major
            <where>
              <if test="keyword != null and keyword != ''">
                AND (major_name LIKE CONCAT('%', #{keyword}, '%') OR major_code LIKE CONCAT('%', #{keyword}, '%'))
              </if>
            </where>
            </script>
            """)
    long count(String keyword);

    @Select("SELECT * FROM major ORDER BY major_code")
    List<Major> listAll();

    @Select("SELECT * FROM major WHERE id=#{id}")
    Major findById(Long id);

    @Select("SELECT COUNT(*) FROM major WHERE major_code=#{code}")
    int countByCode(String code);

    @Insert("""
            INSERT INTO major(major_code, major_name, department, duration_years, intro)
            VALUES(#{majorCode}, #{majorName}, #{department}, #{durationYears}, #{intro})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Major major);

    @Update("""
            UPDATE major SET major_code=#{majorCode}, major_name=#{majorName}, department=#{department},
            duration_years=#{durationYears}, intro=#{intro} WHERE id=#{id}
            """)
    int update(Major major);

    @Delete("DELETE FROM major WHERE id=#{id}")
    int delete(Long id);

    @Select("SELECT COUNT(*) FROM clazz WHERE major_id=#{id}")
    int countClasses(Long id);
}

