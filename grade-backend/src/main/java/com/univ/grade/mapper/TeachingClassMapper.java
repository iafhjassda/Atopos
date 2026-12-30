package com.univ.grade.mapper;

import com.univ.grade.entity.TeachingClass;
import com.univ.grade.vo.TeachingClassVO;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 教学班（开课任务）Mapper 接口
 */
public interface TeachingClassMapper {

    String VO_COLUMNS = """
            SELECT tc.*, sm.semester_name, c.course_code, c.course_name, c.credit, c.course_type,
                   t.name AS teacher_name
            FROM teaching_class tc
            JOIN semester sm ON tc.semester_id=sm.id
            JOIN course c ON tc.course_id=c.id
            JOIN teacher t ON tc.teacher_id=t.id
            """;

    @Select("""
            <script>
            """ + VO_COLUMNS + """
            <where>
              <if test="keyword != null and keyword != ''">
                AND (tc.class_code LIKE CONCAT('%', #{keyword}, '%') OR c.course_name LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="semesterId != null"> AND tc.semester_id=#{semesterId} </if>
              <if test="courseId != null"> AND tc.course_id=#{courseId} </if>
              <if test="teacherId != null"> AND tc.teacher_id=#{teacherId} </if>
              <if test="status != null and status != ''"> AND tc.status=#{status} </if>
            </where>
            ORDER BY tc.id DESC LIMIT #{offset}, #{size}
            </script>
            """)
    List<TeachingClassVO> page(@Param("keyword") String keyword, @Param("semesterId") Long semesterId,
                               @Param("courseId") Long courseId, @Param("teacherId") Long teacherId,
                               @Param("status") String status, @Param("offset") int offset,
                               @Param("size") int size);

    @Select("""
            <script>
            SELECT COUNT(*) FROM teaching_class tc JOIN course c ON tc.course_id=c.id
            <where>
              <if test="keyword != null and keyword != ''">
                AND (tc.class_code LIKE CONCAT('%', #{keyword}, '%') OR c.course_name LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="semesterId != null"> AND tc.semester_id=#{semesterId} </if>
              <if test="courseId != null"> AND tc.course_id=#{courseId} </if>
              <if test="teacherId != null"> AND tc.teacher_id=#{teacherId} </if>
              <if test="status != null and status != ''"> AND tc.status=#{status} </if>
            </where>
            </script>
            """)
    long count(@Param("keyword") String keyword, @Param("semesterId") Long semesterId,
               @Param("courseId") Long courseId, @Param("teacherId") Long teacherId,
               @Param("status") String status);

    @Select(VO_COLUMNS + " WHERE tc.id=#{id}")
    TeachingClassVO findVOById(Long id);

    @Select("SELECT * FROM teaching_class WHERE id=#{id}")
    TeachingClass findById(Long id);

    @Select("SELECT COUNT(*) FROM teaching_class WHERE class_code=#{code}")
    int countByCode(String code);

    @Insert("""
            INSERT INTO teaching_class(class_code, semester_id, course_id, teacher_id, capacity,
                                       classroom, schedule_info, exam_date, status)
            VALUES(#{classCode}, #{semesterId}, #{courseId}, #{teacherId}, #{capacity},
                   #{classroom}, #{scheduleInfo}, #{examDate}, #{status})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TeachingClass tc);

    @Update("""
            UPDATE teaching_class SET class_code=#{classCode}, semester_id=#{semesterId},
            course_id=#{courseId}, teacher_id=#{teacherId}, capacity=#{capacity},
            classroom=#{classroom}, schedule_info=#{scheduleInfo}, exam_date=#{examDate},
            status=#{status} WHERE id=#{id}
            """)
    int update(TeachingClass tc);

    @Update("UPDATE teaching_class SET selected_count=#{count} WHERE id=#{id}")
    int updateSelectedCount(@Param("id") Long id, @Param("count") int count);

    @Update("UPDATE teaching_class SET status=#{status} WHERE id=#{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Delete("DELETE FROM teaching_class WHERE id=#{id}")
    int delete(Long id);

    @Select("SELECT COUNT(*) FROM score WHERE teaching_class_id=#{id}")
    int countScores(Long id);
}

