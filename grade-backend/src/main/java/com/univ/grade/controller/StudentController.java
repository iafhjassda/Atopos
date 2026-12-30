package com.univ.grade.controller;

import com.univ.grade.common.PageResult;
import com.univ.grade.common.R;
import com.univ.grade.security.LoginUser;
import com.univ.grade.security.RequireRole;
import com.univ.grade.security.UserContext;
import com.univ.grade.service.ScoreService;
import com.univ.grade.vo.ScoreVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学生端接口：成绩查询、成绩单、排名、课表
 */
@RestController
@RequestMapping("/student")
@RequireRole("STUDENT")
public class StudentController {

    @Autowired private ScoreService scoreService;

    @GetMapping("/scores")
    public R<PageResult<ScoreVO>> scores(@RequestParam(required = false) Long semesterId,
                                         @RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(scoreService.studentScores(current().getRelatedId(), semesterId, pageNum, pageSize));
    }

    @GetMapping("/transcript")
    public R<Map<String, Object>> transcript() {
        return R.ok(scoreService.transcript(current().getRelatedId()));
    }

    @GetMapping("/ranking")
    public R<Map<String, Object>> ranking(@RequestParam(defaultValue = "class") String scope) {
        return R.ok(scoreService.ranking(current().getRelatedId(), scope));
    }

    @GetMapping("/timetable")
    public R<List<ScoreVO>> timetable(@RequestParam(required = false) Long semesterId) {
        return R.ok(scoreService.timetable(current().getRelatedId(), semesterId));
    }

    private LoginUser current() {
        return UserContext.get();
    }
}

