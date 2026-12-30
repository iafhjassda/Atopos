package com.univ.grade.controller;

import com.univ.grade.common.R;
import com.univ.grade.entity.Semester;
import com.univ.grade.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 公共下拉选项与字典接口，避免前端硬编码
 */
@RestController
@RequestMapping("/common")
public class CommonController {

    @Autowired private MajorMapper majorMapper;
    @Autowired private ClazzMapper clazzMapper;
    @Autowired private CourseMapper courseMapper;
    @Autowired private TeacherMapper teacherMapper;
    @Autowired private SemesterMapper semesterMapper;

    @GetMapping("/options")
    public R<Map<String, Object>> options() {
        Map<String, Object> map = new HashMap<>();
        map.put("majors", majorMapper.listAll());
        map.put("classes", clazzMapper.listAll());
        map.put("courses", courseMapper.listAll());
        map.put("teachers", teacherMapper.listAll());
        map.put("semesters", semesterMapper.listAll());
        map.put("currentSemester", semesterMapper.findCurrent());
        map.put("roles", List.of("ADMIN", "TEACHER", "STUDENT"));
        map.put("courseTypes", List.of("必修", "选修", "通识", "实践"));
        map.put("scoreStatus", List.of("未录入", "已录入", "已提交", "已发布"));
        map.put("classStatus", List.of("成绩录入中", "已提交", "已发布"));
        map.put("defaultPassword", "grade");
        return R.ok(map);
    }
}
