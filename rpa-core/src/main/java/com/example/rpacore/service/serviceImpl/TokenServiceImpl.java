package com.example.rpacore.service.serviceImpl;

import com.example.rpacore.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class TokenServiceImpl implements TokenService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private static final String TOKEN_PREFIX = "token:";

    @Override
    public void saveToken(String username, String token, long expirationSeconds) {
        String key = TOKEN_PREFIX + username;
        stringRedisTemplate.opsForValue().set(key, token, expirationSeconds, TimeUnit.SECONDS);
    }

    @Override
    public void removeToken(String username) {
        String key = TOKEN_PREFIX + username;
        stringRedisTemplate.delete(key);
    }

    @Override
    public String getToken(String username) {
        String key = TOKEN_PREFIX + username;
        return stringRedisTemplate.opsForValue().get(key);
    }

    @Override
    public boolean validateTokenInRedis(String username, String token) {
        String key = TOKEN_PREFIX + username;
        String storedToken = stringRedisTemplate.opsForValue().get(key);
        return token != null && token.equals(storedToken);
    }
}