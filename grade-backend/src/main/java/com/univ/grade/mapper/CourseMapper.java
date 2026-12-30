package com.univ.grade.mapper;

import com.univ.grade.entity.Course;
import com.univ.grade.vo.CourseVO;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 课程 Mapper 接口
 */
public interface CourseMapper {

    String VO_COLUMNS = """
            SELECT c.*, m.major_name FROM course c LEFT JOIN major m ON c.major_id=m.id
            """;

    @Select("""
            <script>
            """ + VO_COLUMNS + """
            <where>
              <if test="keyword != null and keyword != ''">
                AND (c.course_name LIKE CONCAT('%', #{keyword}, '%') OR c.course_code LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="courseType != null and courseType != ''"> AND c.course_type=#{courseType} </if>
              <if test="majorId != null"> AND c.major_id=#{majorId} </if>
            </where>
            ORDER BY c.course_code LIMIT #{offset}, #{size}
            </script>
            """)
    List<CourseVO> page(@Param("keyword") String keyword, @Param("courseType") String courseType,
                        @Param("majorId") Long majorId, @Param("offset") int offset, @Param("size") int size);

    @Select("""
            <script>
            SELECT COUNT(*) FROM course c
            <where>
              <if test="keyword != null and keyword != ''">
                AND (c.course_name LIKE CONCAT('%', #{keyword}, '%') OR c.course_code LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="courseType != null and courseType != ''"> AND c.course_type=#{courseType} </if>
              <if test="majorId != null"> AND c.major_id=#{majorId} </if>
            </where>
            </script>
            """)
    long count(@Param("keyword") String keyword, @Param("courseType") String courseType,
               @Param("majorId") Long majorId);

    @Select("SELECT * FROM course ORDER BY course_code")
    List<Course> listAll();

    @Select(VO_COLUMNS + " WHERE c.id=#{id}")
    CourseVO findVOById(Long id);

    @Select("SELECT * FROM course WHERE id=#{id}")
    Course findById(Long id);

    @Select("SELECT COUNT(*) FROM course WHERE course_code=#{code}")
    int countByCode(String code);

    @Insert("""
            INSERT INTO course(course_code, course_name, credit, course_type, total_hours,
                               theory_hours, practice_hours, major_id, intro)
            VALUES(#{courseCode}, #{courseName}, #{credit}, #{courseType}, #{totalHours},
                   #{theoryHours}, #{practiceHours}, #{majorId}, #{intro})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Course course);

    @Update("""
            UPDATE course SET course_code=#{courseCode}, course_name=#{courseName}, credit=#{credit},
            course_type=#{courseType}, total_hours=#{totalHours}, theory_hours=#{theoryHours},
            practice_hours=#{practiceHours}, major_id=#{majorId}, intro=#{intro} WHERE id=#{id}
            """)
    int update(Course course);

    @Delete("DELETE FROM course WHERE id=#{id}")
    int delete(Long id);

    @Select("SELECT COUNT(*) FROM teaching_class WHERE course_id=#{id}")
    int countTeachingClasses(Long id);
}

