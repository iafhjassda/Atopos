package com.univ.grade.mapper;

import com.univ.grade.entity.Score;
import com.univ.grade.vo.ScoreVO;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * 成绩（选课）记录 Mapper 接口
 */
public interface ScoreMapper {

    String VO_COLUMNS = """
            SELECT sc.id, sc.student_id, st.student_no, st.name AS student_name,
                   cl.class_name, mj.major_name,
                   sc.teaching_class_id, tc.class_code,
                   tc.semester_id, sm.semester_name,
                   c.id AS course_id, c.course_code, c.course_name, c.credit, c.course_type,
                   t.name AS teacher_name,
                   sc.usual_score, sc.exam_score, sc.total_score, sc.grade_point,
                   sc.level_name, sc.retake, sc.status, sc.remark, sc.submit_time
            FROM score sc
            JOIN student st ON sc.student_id=st.id
            LEFT JOIN clazz cl ON st.class_id=cl.id
            LEFT JOIN major mj ON st.major_id=mj.id
            JOIN teaching_class tc ON sc.teaching_class_id=tc.id
            JOIN course c ON tc.course_id=c.id
            JOIN semester sm ON tc.semester_id=sm.id
            LEFT JOIN teacher t ON tc.teacher_id=t.id
            """;

    @Select("""
            <script>
            """ + VO_COLUMNS + """
            <where>
              <if test="studentId != null"> AND sc.student_id=#{studentId} </if>
              <if test="teachingClassId != null"> AND sc.teaching_class_id=#{teachingClassId} </if>
              <if test="teacherId != null"> AND tc.teacher_id=#{teacherId} </if>
              <if test="semesterId != null"> AND tc.semester_id=#{semesterId} </if>
              <if test="courseId != null"> AND tc.course_id=#{courseId} </if>
              <if test="classId != null"> AND st.class_id=#{classId} </if>
              <if test="status != null and status != ''"> AND sc.status=#{status} </if>
              <if test="keyword != null and keyword != ''">
                AND (st.name LIKE CONCAT('%', #{keyword}, '%') OR st.student_no LIKE CONCAT('%', #{keyword}, '%')
                     OR c.course_name LIKE CONCAT('%', #{keyword}, '%'))
              </if>
            </where>
            ORDER BY
            <choose>
              <when test="order == 'student'"> st.student_no, sc.id </when>
              <otherwise> sm.start_date DESC, c.course_code, sc.id </otherwise>
            </choose>
            LIMIT #{offset}, #{size}
            </script>
            """)
    List<ScoreVO> page(@Param("studentId") Long studentId, @Param("teachingClassId") Long teachingClassId,
                       @Param("teacherId") Long teacherId, @Param("semesterId") Long semesterId,
                       @Param("courseId") Long courseId, @Param("classId") Long classId,
                       @Param("status") String status, @Param("keyword") String keyword,
                       @Param("order") String order, @Param("offset") int offset, @Param("size") int size);

    @Select("""
            <script>
            SELECT COUNT(*) FROM score sc
            JOIN student st ON sc.student_id=st.id
            JOIN teaching_class tc ON sc.teaching_class_id=tc.id
            JOIN course c ON tc.course_id=c.id
            <where>
              <if test="studentId != null"> AND sc.student_id=#{studentId} </if>
              <if test="teachingClassId != null"> AND sc.teaching_class_id=#{teachingClassId} </if>
              <if test="teacherId != null"> AND tc.teacher_id=#{teacherId} </if>
              <if test="semesterId != null"> AND tc.semester_id=#{semesterId} </if>
              <if test="courseId != null"> AND tc.course_id=#{courseId} </if>
              <if test="classId != null"> AND st.class_id=#{classId} </if>
              <if test="status != null and status != ''"> AND sc.status=#{status} </if>
              <if test="keyword != null and keyword != ''">
                AND (st.name LIKE CONCAT('%', #{keyword}, '%') OR st.student_no LIKE CONCAT('%', #{keyword}, '%')
                     OR c.course_name LIKE CONCAT('%', #{keyword}, '%'))
              </if>
            </where>
            </script>
            """)
    long count(@Param("studentId") Long studentId, @Param("teachingClassId") Long teachingClassId,
               @Param("teacherId") Long teacherId, @Param("semesterId") Long semesterId,
               @Param("courseId") Long courseId, @Param("classId") Long classId,
               @Param("status") String status, @Param("keyword") String keyword);

    @Select(VO_COLUMNS + " WHERE sc.id=#{id}")
    ScoreVO findVOById(Long id);

    @Select("SELECT * FROM score WHERE id=#{id}")
    Score findById(Long id);

    @Select("SELECT COUNT(*) FROM score WHERE student_id=#{studentId} AND teaching_class_id=#{tcId}")
    int countExists(@Param("studentId") Long studentId, @Param("tcId") Long tcId);

    @Insert("""
            INSERT INTO score(student_id, teaching_class_id, usual_score, exam_score, total_score,
                              grade_point, level_name, retake, status, remark)
            VALUES(#{studentId}, #{teachingClassId}, #{usualScore}, #{examScore}, #{totalScore},
                   #{gradePoint}, #{levelName}, #{retake}, #{status}, #{remark})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Score score);

    @Update("""
            UPDATE score SET usual_score=#{usualScore}, exam_score=#{examScore}, total_score=#{totalScore},
            grade_point=#{gradePoint}, level_name=#{levelName}, retake=#{retake}, status=#{status},
            remark=#{remark} WHERE id=#{id}
            """)
    int update(Score score);

    @Update("UPDATE score SET status=#{status}, submit_time=NOW() WHERE teaching_class_id=#{tcId} AND total_score IS NOT NULL")
    int submitByClass(@Param("tcId") Long tcId, @Param("status") String status);

    @Update("UPDATE score SET status=#{status}, submit_time=NOW() WHERE teaching_class_id=#{tcId}")
    int publishByClass(@Param("tcId") Long tcId, @Param("status") String status);

    @Update("""
            UPDATE score SET status='已录入', submit_time=NULL
            WHERE teaching_class_id=#{tcId} AND total_score IS NOT NULL
            """)
    int returnByClass(Long tcId);

    @Delete("DELETE FROM score WHERE id=#{id}")
    int delete(Long id);

    @Delete("DELETE FROM score WHERE teaching_class_id=#{tcId}")
    int deleteByClass(Long tcId);

    @Delete("DELETE FROM score WHERE student_id=#{studentId}")
    int deleteByStudent(Long studentId);

    @Select("""
            SELECT status, COUNT(*) AS cnt FROM score
            WHERE teaching_class_id=#{tcId} GROUP BY status
            """)
    List<Map<String, Object>> statusStat(Long tcId);
}

