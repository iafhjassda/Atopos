package com.univ.grade.service;

import com.univ.grade.common.BizException;
import com.univ.grade.common.PageResult;
import com.univ.grade.entity.*;
import com.univ.grade.mapper.*;
import com.univ.grade.util.PasswordUtil;
import com.univ.grade.vo.CourseVO;
import com.univ.grade.vo.StudentVO;
import com.univ.grade.vo.TeacherVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 基础数据维护业务：专业、班级、学生、教师、课程、学期、账号
 */
@Service
public class MasterDataService {

    /** 新建学生/教师时生成的初始登录口令 */
    public static final String DEFAULT_PASSWORD = "grade";

    @Autowired private MajorMapper majorMapper;
    @Autowired private ClazzMapper clazzMapper;
    @Autowired private StudentMapper studentMapper;
    @Autowired private TeacherMapper teacherMapper;
    @Autowired private CourseMapper courseMapper;
    @Autowired private SemesterMapper semesterMapper;
    @Autowired private UserMapper userMapper;
    @Autowired private ScoreMapper scoreMapper;
    @Autowired private TeachingClassMapper teachingClassMapper;

    private int offset(int pageNum, int pageSize) {
        return (Math.max(pageNum, 1) - 1) * pageSize;
    }

    // ---------------- 专业 ----------------
    public PageResult<Major> majors(String keyword, int pageNum, int pageSize) {
        return PageResult.of(majorMapper.page(keyword, offset(pageNum, pageSize), pageSize),
                majorMapper.count(keyword), pageNum, pageSize);
    }

    public List<Major> allMajors() {
        return majorMapper.listAll();
    }

    public void saveMajor(Major major) {
        if (major.getId() == null) {
            if (majorMapper.countByCode(major.getMajorCode()) > 0) {
                throw new BizException("专业代码已存在");
            }
            majorMapper.insert(major);
        } else {
            majorMapper.update(major);
        }
    }

    public void deleteMajor(Long id) {
        if (majorMapper.countClasses(id) > 0) {
            throw new BizException("该专业下已有班级，请先调整班级数据");
        }
        majorMapper.delete(id);
    }

    // ---------------- 班级 ----------------
    public PageResult<Clazz> classes(String keyword, Long majorId, String grade, int pageNum, int pageSize) {
        return PageResult.of(clazzMapper.page(keyword, majorId, grade, offset(pageNum, pageSize), pageSize),
                clazzMapper.count(keyword, majorId, grade), pageNum, pageSize);
    }

    public List<Clazz> allClasses() {
        return clazzMapper.listAll();
    }

    public void saveClazz(Clazz clazz) {
        if (clazz.getMajorId() == null) {
            throw new BizException("请选择所属专业");
        }
        if (clazz.getId() == null) {
            if (clazzMapper.countByCode(clazz.getClassCode()) > 0) {
                throw new BizException("班级代码已存在");
            }
            clazzMapper.insert(clazz);
        } else {
            clazzMapper.update(clazz);
        }
    }

    public void deleteClazz(Long id) {
        if (clazzMapper.countStudents(id) > 0) {
            throw new BizException("该班级下已有学生，请先调整学生数据");
        }
        clazzMapper.delete(id);
    }

    // ---------------- 学生 ----------------
    public PageResult<StudentVO> students(String keyword, Long classId, Long majorId,
                                         Integer status, int pageNum, int pageSize) {
        return PageResult.of(studentMapper.page(keyword, classId, majorId, status,
                        offset(pageNum, pageSize), pageSize),
                studentMapper.count(keyword, classId, majorId, status), pageNum, pageSize);
    }

    public StudentVO student(Long id) {
        return studentMapper.findVOById(id);
    }

    @Transactional
    public void saveStudent(Student student) {
        Clazz clazz = clazzMapper.findById(student.getClassId());
        if (clazz == null) {
            throw new BizException("所属班级不存在");
        }
        student.setMajorId(clazz.getMajorId());
        student.setGrade(clazz.getGrade());
        if (student.getStatus() == null) student.setStatus(1);
        if (student.getId() == null) {
            if (studentMapper.countByNo(student.getStudentNo()) > 0) {
                throw new BizException("学号已存在");
            }
            if (userMapper.findByUsername(student.getStudentNo()) == null) {
                SysUser user = new SysUser();
                user.setUsername(student.getStudentNo());
                user.setPassword(PasswordUtil.encode(DEFAULT_PASSWORD));
                user.setRealName(student.getName());
                user.setRole("STUDENT");
                user.setStatus(1);
                user.setPhone(student.getPhone());
                user.setEmail(student.getStudentNo() + "@stu.univ.edu.cn");
                userMapper.insert(user);
                student.setUserId(user.getId());
            }
            studentMapper.insert(student);
        } else {
            studentMapper.update(student);
        }
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = studentMapper.findById(id);
        if (student == null) return;
        if (studentMapper.countScores(id) > 0) {
            scoreMapper.deleteByStudent(id);
        }
        studentMapper.delete(id);
        if (student.getUserId() != null) {
            userMapper.delete(student.getUserId());
        }
    }

    // ---------------- 教师 ----------------
    public PageResult<TeacherVO> teachers(String keyword, String department, int pageNum, int pageSize) {
        return PageResult.of(teacherMapper.page(keyword, department, offset(pageNum, pageSize), pageSize),
                teacherMapper.count(keyword, department), pageNum, pageSize);
    }

    public List<Teacher> allTeachers() {
        return teacherMapper.listAll();
    }

    @Transactional
    public void saveTeacher(Teacher teacher) {
        if (teacher.getStatus() == null) teacher.setStatus(1);
        if (teacher.getId() == null) {
            if (teacherMapper.countByNo(teacher.getTeacherNo()) > 0) {
                throw new BizException("教师工号已存在");
            }
            if (userMapper.findByUsername(teacher.getTeacherNo()) == null) {
                SysUser user = new SysUser();
                user.setUsername(teacher.getTeacherNo());
                user.setPassword(PasswordUtil.encode(DEFAULT_PASSWORD));
                user.setRealName(teacher.getName());
                user.setRole("TEACHER");
                user.setStatus(1);
                user.setPhone(teacher.getPhone());
                user.setEmail(teacher.getTeacherNo().toLowerCase() + "@univ.edu.cn");
                userMapper.insert(user);
                teacher.setUserId(user.getId());
            }
            teacherMapper.insert(teacher);
        } else {
            teacherMapper.update(teacher);
        }
    }

    public void deleteTeacher(Long id) {
        Teacher teacher = teacherMapper.findById(id);
        if (teacher == null) return;
        if (teachingClassMapper.count(null, null, null, id, null) > 0) {
            throw new BizException("该教师已有开课任务，无法删除");
        }
        teacherMapper.delete(id);
        if (teacher.getUserId() != null) {
            userMapper.delete(teacher.getUserId());
        }
    }

    // ---------------- 课程 ----------------
    public PageResult<CourseVO> courses(String keyword, String courseType, Long majorId,
                                       int pageNum, int pageSize) {
        return PageResult.of(courseMapper.page(keyword, courseType, majorId, offset(pageNum, pageSize), pageSize),
                courseMapper.count(keyword, courseType, majorId), pageNum, pageSize);
    }

    public List<Course> allCourses() {
        return courseMapper.listAll();
    }

    public void saveCourse(Course course) {
        if (course.getId() == null) {
            if (courseMapper.countByCode(course.getCourseCode()) > 0) {
                throw new BizException("课程代码已存在");
            }
            courseMapper.insert(course);
        } else {
            courseMapper.update(course);
        }
    }

    public void deleteCourse(Long id) {
        if (courseMapper.countTeachingClasses(id) > 0) {
            throw new BizException("该课程已有教学班，无法删除");
        }
        courseMapper.delete(id);
    }

    // ---------------- 学期 ----------------
    public List<Semester> allSemesters() {
        return semesterMapper.listAll();
    }

    @Transactional
    public void saveSemester(Semester semester) {
        if (semester.getIsCurrent() != null && semester.getIsCurrent() == 1) {
            semesterMapper.clearCurrent();
        }
        if (semester.getId() == null) {
            semesterMapper.insert(semester);
        } else {
            semesterMapper.update(semester);
        }
    }

    public void deleteSemester(Long id) {
        if (teachingClassMapper.count(null, id, null, null, null) > 0) {
            throw new BizException("该学期已有开课任务，无法删除");
        }
        semesterMapper.delete(id);
    }

    // ---------------- 账号 ----------------
    public PageResult<SysUser> users(String keyword, String role, int pageNum, int pageSize) {
        return PageResult.of(userMapper.page(keyword, role, offset(pageNum, pageSize), pageSize),
                userMapper.count(keyword, role), pageNum, pageSize);
    }

    public void saveUser(SysUser user) {
        if (user.getId() == null) {
            if (userMapper.findByUsername(user.getUsername()) != null) {
                throw new BizException("登录账号已存在");
            }
            user.setPassword(PasswordUtil.encode(DEFAULT_PASSWORD));
            userMapper.insert(user);
        } else {
            userMapper.update(user);
        }
    }

    public void resetPassword(Long id) {
        userMapper.updatePassword(id, PasswordUtil.encode(DEFAULT_PASSWORD));
    }

    public void deleteUser(Long id) {
        SysUser user = userMapper.findById(id);
        if (user != null && "ADMIN".equals(user.getRole())) {
            throw new BizException("管理员账号不可删除");
        }
        userMapper.delete(id);
    }
}
