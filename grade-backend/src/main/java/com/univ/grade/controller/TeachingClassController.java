package com.univ.grade.controller;

import com.univ.grade.common.PageResult;
import com.univ.grade.common.R;
import com.univ.grade.entity.TeachingClass;
import com.univ.grade.security.RequireRole;
import com.univ.grade.service.TeachingClassService;
import com.univ.grade.vo.TeachingClassVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 教学班（开课任务）接口
 */
@RestController
@RequestMapping("/teaching-classes")
public class TeachingClassController {

    @Autowired private TeachingClassService service;

    @GetMapping
    @RequireRole({"ADMIN", "TEACHER"})
    public R<PageResult<TeachingClassVO>> page(@RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) Long semesterId,
                                               @RequestParam(required = false) Long courseId,
                                               @RequestParam(required = false) Long teacherId,
                                               @RequestParam(required = false) String status,
                                               @RequestParam(defaultValue = "1") int pageNum,
                                               @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(service.page(keyword, semesterId, courseId, teacherId, status, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public R<TeachingClassVO> detail(@PathVariable Long id) {
        return R.ok(service.detail(id));
    }

    @PostMapping
    @RequireRole("ADMIN")
    public R<Void> add(@RequestBody TeachingClass tc) {
        service.save(tc);
        return R.ok();
    }

    @PutMapping
    @RequireRole("ADMIN")
    public R<Void> update(@RequestBody TeachingClass tc) {
        service.save(tc);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public R<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return R.ok();
    }

    @PostMapping("/{id}/generate")
    @RequireRole("ADMIN")
    public R<Integer> generate(@PathVariable Long id, @RequestParam Long classId) {
        return R.ok(service.generate(id, classId));
    }

    @PostMapping("/{id}/publish")
    @RequireRole("ADMIN")
    public R<Void> publish(@PathVariable Long id) {
        service.publish(id);
        return R.ok();
    }

    @PostMapping("/{id}/return")
    @RequireRole("ADMIN")
    public R<Void> returnToEntry(@PathVariable Long id) {
        service.returnToEntry(id);
        return R.ok();
    }

    @GetMapping("/{id}/status")
    public R<Map<String, Object>> status(@PathVariable Long id) {
        return R.ok(service.statusStat(id));
    }
}

