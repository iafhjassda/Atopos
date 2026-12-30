package com.univ.grade.service;

import com.univ.grade.common.BizException;
import com.univ.grade.common.PageResult;
import com.univ.grade.entity.Score;
import com.univ.grade.entity.Student;
import com.univ.grade.entity.SysLog;
import com.univ.grade.entity.TeachingClass;
import com.univ.grade.mapper.*;
import com.univ.grade.security.LoginUser;
import com.univ.grade.security.UserContext;
import com.univ.grade.vo.TeachingClassVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 开课（教学班）与选课数据生成业务
 */
@Service
public class TeachingClassService {

    @Autowired private TeachingClassMapper teachingClassMapper;
    @Autowired private ScoreMapper scoreMapper;
    @Autowired private StudentMapper studentMapper;
    @Autowired private ClazzMapper clazzMapper;
    @Autowired private LogMapper logMapper;

    public PageResult<TeachingClassVO> page(String keyword, Long semesterId, Long courseId,
                                            Long teacherId, String status, int pageNum, int pageSize) {
        int offset = (Math.max(pageNum, 1) - 1) * pageSize;
        return PageResult.of(teachingClassMapper.page(keyword, semesterId, courseId, teacherId,
                        status, offset, pageSize),
                teachingClassMapper.count(keyword, semesterId, courseId, teacherId, status),
                pageNum, pageSize);
    }

    public TeachingClassVO detail(Long id) {
        return teachingClassMapper.findVOById(id);
    }

    public void save(TeachingClass tc) {
        if (tc.getStatus() == null || tc.getStatus().isEmpty()) tc.setStatus("成绩录入中");
        if (tc.getCapacity() == null) tc.setCapacity(60);
        if (tc.getId() == null) {
            if (teachingClassMapper.countByCode(tc.getClassCode()) > 0) {
                throw new BizException("教学班编号已存在");
            }
            teachingClassMapper.insert(tc);
        } else {
            teachingClassMapper.update(tc);
        }
    }

    @Transactional
    public void delete(Long id) {
        scoreMapper.deleteByClass(id);
        teachingClassMapper.delete(id);
    }

    /**
     * 按行政班批量生成选课名单，为每名学生生成一条待录入的成绩记录
     */
    @Transactional
    public int generate(Long tcId, Long classId) {
        TeachingClass tc = teachingClassMapper.findById(tcId);
        if (tc == null) throw new BizException("教学班不存在");
        if (clazzMapper.findById(classId) == null) throw new BizException("行政班不存在");
        List<Student> students = studentMapper.listByClass(classId);
        int created = 0;
        for (Student student : students) {
            if (scoreMapper.countExists(student.getId(), tcId) > 0) continue;
            Score score = new Score();
            score.setStudentId(student.getId());
            score.setTeachingClassId(tcId);
            score.setStatus("未录入");
            score.setRetake(0);
            scoreMapper.insert(score);
            created++;
        }
        long total = scoreMapper.count(null, tcId, null, null, null, null, null, null);
        teachingClassMapper.updateSelectedCount(tcId, (int) total);
        log("选课管理", "为教学班 " + tc.getClassCode() + " 生成 " + created + " 条选课成绩记录");
        return created;
    }

    /** 发布成绩：把该教学班已出分的记录置为已发布，学生端即可查询 */
    @Transactional
    public void publish(Long tcId) {
        TeachingClass tc = teachingClassMapper.findById(tcId);
        if (tc == null) throw new BizException("教学班不存在");
        scoreMapper.publishByClass(tcId, "已发布");
        teachingClassMapper.updateStatus(tcId, "已发布");
        log("成绩管理", "发布教学班 " + tc.getClassCode() + " 的成绩");
    }

    /** 退回重录：管理员把已提交/已发布的教学班退回成绩录入中 */
    @Transactional
    public void returnToEntry(Long tcId) {
        TeachingClass tc = teachingClassMapper.findById(tcId);
        if (tc == null) throw new BizException("教学班不存在");
        scoreMapper.returnByClass(tcId);
        teachingClassMapper.updateStatus(tcId, "成绩录入中");
        log("成绩管理", "退回教学班 " + tc.getClassCode() + " 的成绩，允许教师重新录入");
    }

    public Map<String, Object> statusStat(Long tcId) {
        Map<String, Object> result = new HashMap<>();
        result.put("detail", teachingClassMapper.findVOById(tcId));
        result.put("statusList", scoreMapper.statusStat(tcId));
        return result;
    }

    private void log(String module, String operation) {
        LoginUser user = UserContext.get();
        SysLog sysLog = new SysLog();
        if (user != null) {
            sysLog.setUserId(user.getUserId());
            sysLog.setUsername(user.getUsername());
        }
        sysLog.setModule(module);
        sysLog.setOperation(operation);
        logMapper.insert(sysLog);
    }
}

