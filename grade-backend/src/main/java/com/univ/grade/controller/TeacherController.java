package com.univ.grade.controller;

import com.univ.grade.common.PageResult;
import com.univ.grade.common.R;
import com.univ.grade.dto.ScoreBatchDTO;
import com.univ.grade.security.LoginUser;
import com.univ.grade.security.RequireRole;
import com.univ.grade.security.UserContext;
import com.univ.grade.service.ScoreService;
import com.univ.grade.service.StatService;
import com.univ.grade.vo.ScoreVO;
import com.univ.grade.vo.TeachingClassVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 教师端接口：授课班、成绩录入、成绩提交、成绩分析
 */
@RestController
@RequestMapping("/teacher")
@RequireRole("TEACHER")
public class TeacherController {

    @Autowired private ScoreService scoreService;
    @Autowired private StatService statService;

    @GetMapping("/classes")
    public R<List<TeachingClassVO>> classes(@RequestParam(required = false) Long semesterId) {
        return R.ok(scoreService.teacherClasses(current().getRelatedId(), semesterId));
    }

    @GetMapping("/scores")
    public R<PageResult<ScoreVO>> scores(@RequestParam Long teachingClassId,
                                         @RequestParam(required = false) String status,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(scoreService.teacherScorePage(current().getRelatedId(), teachingClassId,
                status, keyword, pageNum, pageSize));
    }

    @PutMapping("/scores")
    public R<Integer> saveScores(@RequestBody ScoreBatchDTO dto) {
        return R.ok(scoreService.batchSave(dto, current()));
    }

    @PostMapping("/scores/submit/{tcId}")
    public R<Integer> submit(@PathVariable Long tcId) {
        return R.ok(scoreService.submit(tcId, current()));
    }

    @GetMapping("/analysis/{tcId}")
    public R<Map<String, Object>> analysis(@PathVariable Long tcId) {
        Map<String, Object> result = new HashMap<>();
        result.put("distribution", statService.distribution(null, tcId));
        result.put("semesterTrend", statService.semesterTrend());
        return R.ok(result);
    }

    private LoginUser current() {
        return UserContext.get();
    }
}

