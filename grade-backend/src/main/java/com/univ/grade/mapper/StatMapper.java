package com.univ.grade.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 统计分析 Mapper 接口：首页看板与图表数据
 */
public interface StatMapper {

    @Select("""
            SELECT
              (SELECT COUNT(*) FROM student WHERE status=1) AS studentCount,
              (SELECT COUNT(*) FROM teacher WHERE status=1) AS teacherCount,
              (SELECT COUNT(*) FROM course) AS courseCount,
              (SELECT COUNT(*) FROM major) AS majorCount,
              (SELECT COUNT(*) FROM clazz) AS classCount,
              (SELECT COUNT(*) FROM teaching_class) AS teachingClassCount,
              (SELECT COUNT(*) FROM score) AS scoreCount,
              (SELECT COUNT(*) FROM score WHERE status='已发布') AS publishedCount,
              (SELECT COUNT(*) FROM score WHERE status='未录入') AS pendingCount,
              (SELECT COUNT(*) FROM score WHERE total_score BETWEEN 0 AND 59.9) AS failCount,
              (SELECT ROUND(AVG(total_score),2) FROM score WHERE total_score IS NOT NULL) AS avgScore
            """)
    Map<String, Object> overview();

    @Select("""
            <script>
            SELECT CASE
              WHEN total_score &gt;= 90 THEN '90-100'
              WHEN total_score &gt;= 80 THEN '80-89'
              WHEN total_score &gt;= 70 THEN '70-79'
              WHEN total_score &gt;= 60 THEN '60-69'
              ELSE '0-59' END AS rangeName, COUNT(*) AS cnt
            FROM score sc JOIN teaching_class tc ON sc.teaching_class_id=tc.id
            WHERE sc.total_score IS NOT NULL
            <if test="semesterId != null"> AND tc.semester_id=#{semesterId} </if>
            <if test="tcId != null"> AND sc.teaching_class_id=#{tcId} </if>
            GROUP BY rangeName ORDER BY rangeName
            </script>
            """)
    List<Map<String, Object>> distribution(@Param("semesterId") Long semesterId, @Param("tcId") Long tcId);

    @Select("""
            <script>
            SELECT m.major_name AS name, ROUND(AVG(sc.total_score),2) AS avgScore, COUNT(*) AS cnt
            FROM score sc
            JOIN student st ON sc.student_id=st.id
            JOIN major m ON st.major_id=m.id
            WHERE sc.total_score IS NOT NULL
            <if test="semesterId != null"> AND (SELECT semester_id FROM teaching_class WHERE id=sc.teaching_class_id)=#{semesterId} </if>
            GROUP BY m.major_name ORDER BY avgScore DESC
            </script>
            """)
    List<Map<String, Object>> majorAverage(@Param("semesterId") Long semesterId);

    @Select("""
            SELECT sm.semester_name AS name, ROUND(AVG(sc.total_score),2) AS avgScore, COUNT(*) AS cnt
            FROM score sc JOIN teaching_class tc ON sc.teaching_class_id=tc.id
            JOIN semester sm ON tc.semester_id=sm.id
            WHERE sc.total_score IS NOT NULL
            GROUP BY sm.id, sm.semester_name ORDER BY sm.start_date
            """)
    List<Map<String, Object>> semesterTrend();

    @Select("""
            SELECT sc.status AS name, COUNT(*) AS value FROM score sc GROUP BY sc.status
            """)
    List<Map<String, Object>> scoreStatusPie();

    @Select("""
            <script>
            SELECT st.student_no, st.name AS studentName, cl.class_name, mj.major_name,
                   ROUND(SUM(sc.grade_point * c.credit) / SUM(c.credit), 2) AS gpa,
                   ROUND(AVG(sc.total_score), 2) AS avgScore, SUM(c.credit) AS totalCredit,
                   COUNT(*) AS courseCount
            FROM score sc
            JOIN student st ON sc.student_id=st.id
            LEFT JOIN clazz cl ON st.class_id=cl.id
            LEFT JOIN major mj ON st.major_id=mj.id
            JOIN teaching_class tc ON sc.teaching_class_id=tc.id
            JOIN course c ON tc.course_id=c.id
            WHERE sc.status='已发布' AND sc.total_score IS NOT NULL
            <if test="classId != null"> AND st.class_id=#{classId} </if>
            <if test="majorId != null"> AND st.major_id=#{majorId} </if>
            GROUP BY st.id, st.student_no, st.name, cl.class_name, mj.major_name
            ORDER BY gpa DESC LIMIT #{limit}
            </script>
            """)
    List<Map<String, Object>> ranking(@Param("classId") Long classId, @Param("majorId") Long majorId,
                                     @Param("limit") int limit);
}

