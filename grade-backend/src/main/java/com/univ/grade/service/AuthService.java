package com.univ.grade.service;

import com.univ.grade.common.BizException;
import com.univ.grade.dto.LoginDTO;
import com.univ.grade.dto.PasswordDTO;
import com.univ.grade.entity.Student;
import com.univ.grade.entity.SysUser;
import com.univ.grade.entity.Teacher;
import com.univ.grade.mapper.StudentMapper;
import com.univ.grade.mapper.TeacherMapper;
import com.univ.grade.mapper.UserMapper;
import com.univ.grade.security.LoginUser;
import com.univ.grade.security.TokenService;
import com.univ.grade.security.UserContext;
import com.univ.grade.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证与个人中心业务
 */
@Service
public class AuthService {

    @Autowired private UserMapper userMapper;
    @Autowired private StudentMapper studentMapper;
    @Autowired private TeacherMapper teacherMapper;
    @Autowired private TokenService tokenService;

    public Map<String, Object> login(LoginDTO dto) {
        SysUser user = userMapper.findByUsername(dto.getUsername());
        if (user == null || !PasswordUtil.encode(dto.getPassword()).equals(user.getPassword())) {
            throw new BizException(401, "账号或口令错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(403, "账号已被停用，请联系管理员");
        }
        Long relatedId = null;
        if ("TEACHER".equals(user.getRole())) {
            Teacher t = teacherMapper.findByUserId(user.getId());
            relatedId = t == null ? null : t.getId();
        } else if ("STUDENT".equals(user.getRole())) {
            Student s = studentMapper.findByUserId(user.getId());
            relatedId = s == null ? null : s.getId();
        }
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(),
                user.getRealName(), user.getRole(), relatedId);
        String token = tokenService.create(loginUser);
        userMapper.updateLastLogin(user.getId());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", loginUser);
        return result;
    }

    public LoginUser info() {
        return UserContext.get();
    }

    public void logout(String token) {
        tokenService.remove(token);
    }

    public void changePassword(PasswordDTO dto) {
        LoginUser current = UserContext.get();
        SysUser user = userMapper.findById(current.getUserId());
        if (!PasswordUtil.encode(dto.getOldPassword()).equals(user.getPassword())) {
            throw new BizException("原口令不正确");
        }
        if (dto.getNewPassword() == null || dto.getNewPassword().length() < 4) {
            throw new BizException("新口令长度不能少于4位");
        }
        userMapper.updatePassword(user.getId(), PasswordUtil.encode(dto.getNewPassword()));
    }
}

