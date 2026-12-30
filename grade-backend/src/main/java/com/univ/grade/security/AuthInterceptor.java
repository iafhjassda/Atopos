package com.univ.grade.security;

import com.univ.grade.common.BizException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

/**
 * 登录校验 + 角色鉴权拦截器
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final TokenService tokenService;

    public AuthInterceptor(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod method)) {
            return true;
        }
        String token = request.getHeader("Authorization");
        if (token == null || token.isEmpty()) {
            token = request.getHeader("X-Token");
        }
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        LoginUser user = tokenService.verify(token);
        if (user == null) {
            throw new BizException(401, "登录已失效，请重新登录");
        }
        UserContext.set(user);

        RequireRole annotation = method.getMethodAnnotation(RequireRole.class);
        if (annotation == null) {
            annotation = method.getBeanType().getAnnotation(RequireRole.class);
        }
        if (annotation != null && annotation.value().length > 0
                && Arrays.stream(annotation.value()).noneMatch(r -> r.equals(user.getRole()))) {
            throw new BizException(403, "当前角色无权访问该功能");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }
}

