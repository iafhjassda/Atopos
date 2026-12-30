package com.univ.grade.service;

import com.univ.grade.common.BizException;
import com.univ.grade.common.PageResult;
import com.univ.grade.dto.ScoreBatchDTO;
import com.univ.grade.dto.ScoreItemDTO;
import com.univ.grade.entity.Score;
import com.univ.grade.entity.Student;
import com.univ.grade.entity.SysLog;
import com.univ.grade.entity.TeachingClass;
import com.univ.grade.mapper.*;
import com.univ.grade.security.LoginUser;
import com.univ.grade.util.GradeCalculator;
import com.univ.grade.vo.ScoreVO;
import com.univ.grade.vo.TeachingClassVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 成绩录入、提交、查询、绩点与排名业务
 */
@Service
public class ScoreService {

    @Autowired private ScoreMapper scoreMapper;
    @Autowired private TeachingClassMapper teachingClassMapper;
    @Autowired private StudentMapper studentMapper;
    @Autowired private StatMapper statMapper;
    @Autowired private LogMapper logMapper;

    private int offset(int pageNum, int pageSize) {
        return (Math.max(pageNum, 1) - 1) * pageSize;
    }

    public List<TeachingClassVO> teacherClasses(Long teacherId, Long semesterId) {
        return teachingClassMapper.page(null, semesterId, null, teacherId, null, 0, 500);
    }

    public PageResult<ScoreVO> teacherScorePage(Long teacherId, Long tcId, String status,
                                                String keyword, int pageNum, int pageSize) {
        return PageResult.of(scoreMapper.page(null, tcId, teacherId, null, null, null, status,
                        keyword, "student", offset(pageNum, pageSize), pageSize),
                scoreMapper.count(null, tcId, teacherId, null, null, null, status, keyword),
                pageNum, pageSize);
    }

    /** 教师批量录入成绩：校验数据权限、分数区间与状态，再按公式换算总评/绩点/等级 */
    @Transactional
    public int batchSave(ScoreBatchDTO dto, LoginUser user) {
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BizException("没有需要保存的成绩数据");
        }
        int saved = 0;
        for (ScoreItemDTO item : dto.getItems()) {
            Score score = scoreMapper.findById(item.getScoreId());
            if (score == null) continue;
            TeachingClass tc = teachingClassMapper.findById(score.getTeachingClassId());
            if (tc == null || !Objects.equals(tc.getTeacherId(), user.getRelatedId())) {
                throw new BizException(403, "无权录入该教学班成绩");
            }
            if ("已提交".equals(score.getStatus()) || "已发布".equals(score.getStatus())) {
                throw new BizException("已提交或已发布的成绩不可修改，请先由管理员退回");
            }
            Double usual = item.getUsualScore();
            Double exam = item.getExamScore();
            if (usual == null && exam == null) continue;
            if (usual != null && (usual < 0 || usual > 100)) throw new BizException("平时成绩应在 0~100 之间");
            if (exam != null && (exam < 0 || exam > 100)) throw new BizException("期末成绩应在 0~100 之间");
            if (usual == null || exam == null) {
                throw new BizException("平时成绩与期末成绩需同时填写");
            }
            double total = GradeCalculator.total(usual, exam);
            score.setUsualScore(GradeCalculator.round(usual));
            score.setExamScore(GradeCalculator.round(exam));
            score.setTotalScore(total);
            score.setGradePoint(GradeCalculator.point(total));
            score.setLevelName(GradeCalculator.level(total));
            score.setStatus("已录入");
            score.setRemark(item.getRemark());
            scoreMapper.update(score);
            saved++;
        }
        log(user, "成绩管理", "批量录入并保存 " + saved + " 条成绩");
        return saved;
    }

    /** 教师提交成绩，提交后不可再修改 */
    @Transactional
    public int submit(Long tcId, LoginUser user) {
        TeachingClass tc = teachingClassMapper.findById(tcId);
        if (tc == null || !Objects.equals(tc.getTeacherId(), user.getRelatedId())) {
            throw new BizException(403, "无权提交该教学班成绩");
        }
        int count = scoreMapper.submitByClass(tcId, "已提交");
        teachingClassMapper.updateStatus(tcId, "已提交");
        log(user, "成绩管理", "提交教学班 " + tc.getClassCode() + " 的成绩");
        return count;
    }

    public PageResult<ScoreVO> studentScores(Long studentId, Long semesterId, int pageNum, int pageSize) {
        return PageResult.of(scoreMapper.page(studentId, null, null, semesterId, null, null,
                        "已发布", null, null, offset(pageNum, pageSize), pageSize),
                scoreMapper.count(studentId, null, null, semesterId, null, null, "已发布", null),
                pageNum, pageSize);
    }

    /** 成绩单：已发布课程 + 加权平均绩点 GPA */
    public Map<String, Object> transcript(Long studentId) {
        Student student = studentMapper.findById(studentId);
        List<ScoreVO> list = scoreMapper.page(studentId, null, null, null, null, null,
                "已发布", null, null, 0, 1000);
        double creditSum = 0, pointSum = 0, scoreSum = 0;
        int failCount = 0;
        for (ScoreVO vo : list) {
            double credit = vo.getCredit() == null ? 0 : vo.getCredit();
            creditSum += credit;
            pointSum += (vo.getGradePoint() == null ? 0 : vo.getGradePoint()) * credit;
            if (vo.getTotalScore() != null) {
                scoreSum += vo.getTotalScore();
                if (vo.getTotalScore() < 60) failCount++;
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("student", student);
        result.put("list", list);
        result.put("gpa", creditSum == 0 ? 0 : Math.round(pointSum / creditSum * 100) / 100.0);
        result.put("totalCredit", creditSum);
        result.put("avgScore", list.isEmpty() ? 0 : Math.round(scoreSum / list.size() * 100) / 100.0);
        result.put("courseCount", list.size());
        result.put("failCount", failCount);
        return result;
    }

    /** 班级排名或专业排名 */
    public Map<String, Object> ranking(Long studentId, String scope) {
        Student student = studentMapper.findById(studentId);
        if (student == null) throw new BizException("学生信息不存在");
        Long classId = "class".equals(scope) ? student.getClassId() : null;
        Long majorId = "major".equals(scope) ? student.getMajorId() : null;
        List<Map<String, Object>> list = statMapper.ranking(classId, majorId, 100);
        int myRank = 0;
        for (int i = 0; i < list.size(); i++) {
            Map<String, Object> row = list.get(i);
            row.put("rank", i + 1);
            row.put("isMe", Objects.equals(row.get("student_no"), student.getStudentNo()));
            if (Boolean.TRUE.equals(row.get("isMe"))) myRank = i + 1;
        }
        Map<String, Object> result = new HashMap<>();
        result.put("scope", scope);
        result.put("list", list);
        result.put("myRank", myRank);
        result.put("total", list.size());
        return result;
    }

    /** 学生课表：按学期查看自己所选的教学班 */
    public List<ScoreVO> timetable(Long studentId, Long semesterId) {
        return scoreMapper.page(studentId, null, null, semesterId, null, null,
                null, null, null, 0, 500);
    }

    private void log(LoginUser user, String module, String operation) {
        SysLog sysLog = new SysLog();
        sysLog.setUserId(user.getUserId());
        sysLog.setUsername(user.getUsername());
        sysLog.setModule(module);
        sysLog.setOperation(operation);
        logMapper.insert(sysLog);
    }
}

