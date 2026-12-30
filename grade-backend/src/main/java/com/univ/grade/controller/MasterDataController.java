package com.univ.grade.controller;

import com.univ.grade.common.PageResult;
import com.univ.grade.common.R;
import com.univ.grade.entity.*;
import com.univ.grade.security.RequireRole;
import com.univ.grade.service.MasterDataService;
import com.univ.grade.vo.CourseVO;
import com.univ.grade.vo.StudentVO;
import com.univ.grade.vo.TeacherVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 基础数据维护接口（仅管理员可访问）
 */
@RestController
@RequireRole("ADMIN")
public class MasterDataController {

    @Autowired private MasterDataService service;

    // 专业
    @GetMapping("/majors")
    public R<PageResult<Major>> majors(@RequestParam(required = false) String keyword,
                                       @RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(service.majors(keyword, pageNum, pageSize));
    }

    @PostMapping("/majors")
    public R<Void> addMajor(@RequestBody Major major) {
        service.saveMajor(major);
        return R.ok();
    }

    @PutMapping("/majors")
    public R<Void> updateMajor(@RequestBody Major major) {
        service.saveMajor(major);
        return R.ok();
    }

    @DeleteMapping("/majors/{id}")
    public R<Void> deleteMajor(@PathVariable Long id) {
        service.deleteMajor(id);
        return R.ok();
    }

    // 班级
    @GetMapping("/classes")
    public R<PageResult<Clazz>> classes(@RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) Long majorId,
                                        @RequestParam(required = false) String grade,
                                        @RequestParam(defaultValue = "1") int pageNum,
                                        @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(service.classes(keyword, majorId, grade, pageNum, pageSize));
    }

    @PostMapping("/classes")
    public R<Void> addClazz(@RequestBody Clazz clazz) {
        service.saveClazz(clazz);
        return R.ok();
    }

    @PutMapping("/classes")
    public R<Void> updateClazz(@RequestBody Clazz clazz) {
        service.saveClazz(clazz);
        return R.ok();
    }

    @DeleteMapping("/classes/{id}")
    public R<Void> deleteClazz(@PathVariable Long id) {
        service.deleteClazz(id);
        return R.ok();
    }

    // 学生
    @GetMapping("/students")
    public R<PageResult<StudentVO>> students(@RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) Long classId,
                                             @RequestParam(required = false) Long majorId,
                                             @RequestParam(required = false) Integer status,
                                             @RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(service.students(keyword, classId, majorId, status, pageNum, pageSize));
    }

    @GetMapping("/students/{id}")
    public R<StudentVO> student(@PathVariable Long id) {
        return R.ok(service.student(id));
    }

    @PostMapping("/students")
    public R<Void> addStudent(@RequestBody Student student) {
        service.saveStudent(student);
        return R.ok();
    }

    @PutMapping("/students")
    public R<Void> updateStudent(@RequestBody Student student) {
        service.saveStudent(student);
        return R.ok();
    }

    @DeleteMapping("/students/{id}")
    public R<Void> deleteStudent(@PathVariable Long id) {
        service.deleteStudent(id);
        return R.ok();
    }

    // 教师
    @GetMapping("/teachers")
    public R<PageResult<TeacherVO>> teachers(@RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) String department,
                                             @RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(service.teachers(keyword, department, pageNum, pageSize));
    }

    @PostMapping("/teachers")
    public R<Void> addTeacher(@RequestBody Teacher teacher) {
        service.saveTeacher(teacher);
        return R.ok();
    }

    @PutMapping("/teachers")
    public R<Void> updateTeacher(@RequestBody Teacher teacher) {
        service.saveTeacher(teacher);
        return R.ok();
    }

    @DeleteMapping("/teachers/{id}")
    public R<Void> deleteTeacher(@PathVariable Long id) {
        service.deleteTeacher(id);
        return R.ok();
    }

    // 课程
    @GetMapping("/courses")
    public R<PageResult<CourseVO>> courses(@RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) String courseType,
                                           @RequestParam(required = false) Long majorId,
                                           @RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(service.courses(keyword, courseType, majorId, pageNum, pageSize));
    }

    @PostMapping("/courses")
    public R<Void> addCourse(@RequestBody Course course) {
        service.saveCourse(course);
        return R.ok();
    }

    @PutMapping("/courses")
    public R<Void> updateCourse(@RequestBody Course course) {
        service.saveCourse(course);
        return R.ok();
    }

    @DeleteMapping("/courses/{id}")
    public R<Void> deleteCourse(@PathVariable Long id) {
        service.deleteCourse(id);
        return R.ok();
    }

    // 学期
    @GetMapping("/semesters")
    public R<List<Semester>> semesters() {
        return R.ok(service.allSemesters());
    }

    @PostMapping("/semesters")
    public R<Void> addSemester(@RequestBody Semester semester) {
        service.saveSemester(semester);
        return R.ok();
    }

    @PutMapping("/semesters")
    public R<Void> updateSemester(@RequestBody Semester semester) {
        service.saveSemester(semester);
        return R.ok();
    }

    @DeleteMapping("/semesters/{id}")
    public R<Void> deleteSemester(@PathVariable Long id) {
        service.deleteSemester(id);
        return R.ok();
    }

    // 账号
    @GetMapping("/users")
    public R<PageResult<SysUser>> users(@RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) String role,
                                        @RequestParam(defaultValue = "1") int pageNum,
                                        @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(service.users(keyword, role, pageNum, pageSize));
    }

    @PostMapping("/users")
    public R<Void> addUser(@RequestBody SysUser user) {
        service.saveUser(user);
        return R.ok();
    }

    @PutMapping("/users")
    public R<Void> updateUser(@RequestBody SysUser user) {
        service.saveUser(user);
        return R.ok();
    }

    @PostMapping("/users/{id}/reset-password")
    public R<Void> resetPassword(@PathVariable Long id) {
        service.resetPassword(id);
        return R.ok();
    }

    @DeleteMapping("/users/{id}")
    public R<Void> deleteUser(@PathVariable Long id) {
        service.deleteUser(id);
        return R.ok();
    }
}

