package com.univ.grade.mapper;

import com.univ.grade.entity.Student;
import com.univ.grade.vo.StudentVO;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 学生 Mapper 接口
 */
public interface StudentMapper {

    String VO_COLUMNS = """
            SELECT s.id, s.student_no, s.name, s.gender, s.birth_date, s.class_id,
                   c.class_code, c.class_name, s.major_id, m.major_name, s.grade,
                   s.phone, s.enroll_date, s.status, u.username
            FROM student s
            LEFT JOIN clazz c ON s.class_id=c.id
            LEFT JOIN major m ON s.major_id=m.id
            LEFT JOIN sys_user u ON s.user_id=u.id
            """;

    @Select("""
            <script>
            """ + VO_COLUMNS + """
            <where>
              <if test="keyword != null and keyword != ''">
                AND (s.name LIKE CONCAT('%', #{keyword}, '%') OR s.student_no LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="classId != null"> AND s.class_id=#{classId} </if>
              <if test="majorId != null"> AND s.major_id=#{majorId} </if>
              <if test="status != null"> AND s.status=#{status} </if>
            </where>
            ORDER BY s.student_no LIMIT #{offset}, #{size}
            </script>
            """)
    List<StudentVO> page(@Param("keyword") String keyword, @Param("classId") Long classId,
                         @Param("majorId") Long majorId, @Param("status") Integer status,
                         @Param("offset") int offset, @Param("size") int size);

    @Select("""
            <script>
            SELECT COUNT(*) FROM student s
            <where>
              <if test="keyword != null and keyword != ''">
                AND (s.name LIKE CONCAT('%', #{keyword}, '%') OR s.student_no LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="classId != null"> AND s.class_id=#{classId} </if>
              <if test="majorId != null"> AND s.major_id=#{majorId} </if>
              <if test="status != null"> AND s.status=#{status} </if>
            </where>
            </script>
            """)
    long count(@Param("keyword") String keyword, @Param("classId") Long classId,
               @Param("majorId") Long majorId, @Param("status") Integer status);

    @Select(VO_COLUMNS + " WHERE s.id=#{id}")
    StudentVO findVOById(Long id);

    @Select("SELECT * FROM student WHERE id=#{id}")
    Student findById(Long id);

    @Select("SELECT * FROM student WHERE user_id=#{userId}")
    Student findByUserId(Long userId);

    @Select("SELECT * FROM student WHERE student_no=#{no}")
    Student findByNo(String no);

    @Select("SELECT * FROM student WHERE class_id=#{classId} AND status=1 ORDER BY student_no")
    List<Student> listByClass(Long classId);

    @Select("""
            <script>
            SELECT * FROM student WHERE class_id IN
            <foreach collection="ids" item="id" open="(" separator="," close=")">#{id}</foreach>
            AND status=1 ORDER BY student_no
            </script>
            """)
    List<Student> listByClassIds(@Param("ids") List<Long> ids);

    @Select("SELECT COUNT(*) FROM student WHERE student_no=#{no}")
    int countByNo(String no);

    @Insert("""
            INSERT INTO student(student_no, name, gender, birth_date, class_id, major_id, grade,
                                phone, enroll_date, status, user_id)
            VALUES(#{studentNo}, #{name}, #{gender}, #{birthDate}, #{classId}, #{majorId},
                   #{grade}, #{phone}, #{enrollDate}, #{status}, #{userId})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Student student);

    @Update("""
            UPDATE student SET student_no=#{studentNo}, name=#{name}, gender=#{gender},
            birth_date=#{birthDate}, class_id=#{classId}, major_id=#{majorId}, grade=#{grade},
            phone=#{phone}, enroll_date=#{enrollDate}, status=#{status} WHERE id=#{id}
            """)
    int update(Student student);

    @Update("UPDATE student SET user_id=#{userId} WHERE id=#{id}")
    int updateUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Delete("DELETE FROM student WHERE id=#{id}")
    int delete(Long id);

    @Select("SELECT COUNT(*) FROM score WHERE student_id=#{id}")
    int countScores(Long id);
}

