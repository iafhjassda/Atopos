package com.univ.grade.security;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 轻量令牌服务：登录成功后签发随机令牌，后续请求凭令牌识别身份与角色。
 * 令牌有效期 8 小时，服务重启后需重新登录（课程设计演示场景下足够使用）。
 */
@Service
public class TokenService {

    private static final long EXPIRE_MILLIS = 8 * 60 * 60 * 1000L;

    private final Map<String, LoginUser> tokens = new ConcurrentHashMap<>();
    private final Map<String, Long> expireAt = new ConcurrentHashMap<>();

    public String create(LoginUser user) {
        String token = UUID.randomUUID().toString().replace("-", "");
        tokens.put(token, user);
        expireAt.put(token, System.currentTimeMillis() + EXPIRE_MILLIS);
        return token;
    }

    public LoginUser verify(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        Long deadline = expireAt.get(token);
        if (deadline == null || deadline < System.currentTimeMillis()) {
            remove(token);
            return null;
        }
        return tokens.get(token);
    }

    public void remove(String token) {
        tokens.remove(token);
        expireAt.remove(token);
    }
}

