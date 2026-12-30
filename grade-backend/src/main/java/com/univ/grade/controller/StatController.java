package com.univ.grade.controller;

import com.univ.grade.common.R;
import com.univ.grade.security.RequireRole;
import com.univ.grade.service.StatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 统计分析接口：首页看板与 ECharts 图表数据
 */
@RestController
@RequestMapping("/stats")
public class StatController {

    @Autowired private StatService statService;

    @GetMapping("/overview")
    public R<Map<String, Object>> overview() {
        return R.ok(statService.overview());
    }

    @GetMapping("/distribution")
    @RequireRole({"ADMIN", "TEACHER"})
    public R<List<Map<String, Object>>> distribution(@RequestParam(required = false) Long semesterId,
                                                     @RequestParam(required = false) Long tcId) {
        return R.ok(statService.distribution(semesterId, tcId));
    }

    @GetMapping("/major-average")
    @RequireRole("ADMIN")
    public R<List<Map<String, Object>>> majorAverage(@RequestParam(required = false) Long semesterId) {
        return R.ok(statService.majorAverage(semesterId));
    }

    @GetMapping("/semester-trend")
    @RequireRole({"ADMIN", "TEACHER"})
    public R<List<Map<String, Object>>> semesterTrend() {
        return R.ok(statService.semesterTrend());
    }

    @GetMapping("/score-status")
    @RequireRole("ADMIN")
    public R<List<Map<String, Object>>> scoreStatus() {
        return R.ok(statService.scoreStatusPie());
    }

    @GetMapping("/ranking")
    @RequireRole("ADMIN")
    public R<List<Map<String, Object>>> ranking(@RequestParam(required = false) Long classId,
                                                @RequestParam(required = false) Long majorId,
                                                @RequestParam(defaultValue = "20") int limit) {
        return R.ok(statService.ranking(classId, majorId, limit));
    }
}

