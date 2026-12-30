package com.univ.grade.mapper;

import com.univ.grade.entity.Semester;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 学期 Mapper 接口
 */
public interface SemesterMapper {

    @Select("SELECT * FROM semester ORDER BY start_date DESC")
    List<Semester> listAll();

    @Select("SELECT * FROM semester WHERE id=#{id}")
    Semester findById(Long id);

    @Select("SELECT * FROM semester WHERE is_current=1 LIMIT 1")
    Semester findCurrent();

    @Insert("""
            INSERT INTO semester(semester_name, start_date, end_date, is_current)
            VALUES(#{semesterName}, #{startDate}, #{endDate}, #{isCurrent})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Semester semester);

    @Update("""
            UPDATE semester SET semester_name=#{semesterName}, start_date=#{startDate},
            end_date=#{endDate}, is_current=#{isCurrent} WHERE id=#{id}
            """)
    int update(Semester semester);

    @Update("UPDATE semester SET is_current=0")
    int clearCurrent();

    @Delete("DELETE FROM semester WHERE id=#{id}")
    int delete(Long id);
}
