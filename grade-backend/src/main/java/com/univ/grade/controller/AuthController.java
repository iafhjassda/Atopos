package com.univ.grade.controller;

import com.univ.grade.common.R;
import com.univ.grade.dto.LoginDTO;
import com.univ.grade.dto.PasswordDTO;
import com.univ.grade.security.LoginUser;
import com.univ.grade.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证接口：登录、登出、当前用户信息、修改口令
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired private AuthService authService;

    @PostMapping("/login")
    public R<Map<String, Object>> login(@RequestBody LoginDTO dto) {
        return R.ok(authService.login(dto));
    }

    @GetMapping("/info")
    public R<LoginUser> info() {
        return R.ok(authService.info());
    }

    @PostMapping("/logout")
    public R<Void> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        authService.logout(token == null ? "" : token.replace("Bearer ", ""));
        return R.ok();
    }

    @PutMapping("/password")
    public R<Void> changePassword(@RequestBody PasswordDTO dto) {
        authService.changePassword(dto);
        return R.ok();
    }
}

