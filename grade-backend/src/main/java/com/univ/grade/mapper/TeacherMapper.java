package com.univ.grade.mapper;

import com.univ.grade.entity.Teacher;
import com.univ.grade.vo.TeacherVO;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 教师 Mapper 接口
 */
public interface TeacherMapper {

    String VO_COLUMNS = """
            SELECT t.id, t.teacher_no, t.name, t.gender, t.title, t.department,
                   t.phone, t.status, u.username
            FROM teacher t LEFT JOIN sys_user u ON t.user_id=u.id
            """;

    @Select("""
            <script>
            """ + VO_COLUMNS + """
            <where>
              <if test="keyword != null and keyword != ''">
                AND (t.name LIKE CONCAT('%', #{keyword}, '%') OR t.teacher_no LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="department != null and department != ''"> AND t.department=#{department} </if>
            </where>
            ORDER BY t.teacher_no LIMIT #{offset}, #{size}
            </script>
            """)
    List<TeacherVO> page(@Param("keyword") String keyword, @Param("department") String department,
                         @Param("offset") int offset, @Param("size") int size);

    @Select("""
            <script>
            SELECT COUNT(*) FROM teacher t
            <where>
              <if test="keyword != null and keyword != ''">
                AND (t.name LIKE CONCAT('%', #{keyword}, '%') OR t.teacher_no LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="department != null and department != ''"> AND t.department=#{department} </if>
            </where>
            </script>
            """)
    long count(@Param("keyword") String keyword, @Param("department") String department);

    @Select("SELECT * FROM teacher ORDER BY teacher_no")
    List<Teacher> listAll();

    @Select(VO_COLUMNS + " WHERE t.id=#{id}")
    TeacherVO findVOById(Long id);

    @Select("SELECT * FROM teacher WHERE id=#{id}")
    Teacher findById(Long id);

    @Select("SELECT * FROM teacher WHERE user_id=#{userId}")
    Teacher findByUserId(Long userId);

    @Select("SELECT COUNT(*) FROM teacher WHERE teacher_no=#{no}")
    int countByNo(String no);

    @Insert("""
            INSERT INTO teacher(teacher_no, name, gender, title, department, phone, status, user_id)
            VALUES(#{teacherNo}, #{name}, #{gender}, #{title}, #{department}, #{phone}, #{status}, #{userId})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Teacher teacher);

    @Update("""
            UPDATE teacher SET teacher_no=#{teacherNo}, name=#{name}, gender=#{gender},
            title=#{title}, department=#{department}, phone=#{phone}, status=#{status} WHERE id=#{id}
            """)
    int update(Teacher teacher);

    @Update("UPDATE teacher SET user_id=#{userId} WHERE id=#{id}")
    int updateUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Delete("DELETE FROM teacher WHERE id=#{id}")
    int delete(Long id);
}

