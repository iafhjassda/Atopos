package com.univ.grade.controller;

import com.univ.grade.common.R;
import com.univ.grade.entity.Notice;
import com.univ.grade.entity.SysLog;
import com.univ.grade.security.LoginUser;
import com.univ.grade.security.RequireRole;
import com.univ.grade.security.UserContext;
import com.univ.grade.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 公告与操作日志接口
 */
@RestController
@RequestMapping("/notices")
public class NoticeController {

    @Autowired private NoticeService service;

    @GetMapping
    public R<List<Notice>> visible() {
        return R.ok(service.visible(UserContext.get().getRole()));
    }

    @GetMapping("/all")
    @RequireRole("ADMIN")
    public R<List<Notice>> all() {
        return R.ok(service.all());
    }

    @PostMapping
    @RequireRole("ADMIN")
    public R<Void> add(@RequestBody Notice notice) {
        LoginUser user = UserContext.get();
        service.save(notice, user.getUserId());
        return R.ok();
    }

    @PutMapping
    @RequireRole("ADMIN")
    public R<Void> update(@RequestBody Notice notice) {
        service.save(notice, null);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public R<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return R.ok();
    }

    @GetMapping("/logs")
    @RequireRole("ADMIN")
    public R<List<SysLog>> logs() {
        return R.ok(service.logs());
    }
}

