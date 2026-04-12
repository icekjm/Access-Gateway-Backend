package com.kjm.authgate.auth.token;

import com.kjm.authgate.auth.jwt.JwtProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {
    private final RedisTemplate<String, String> redisTemplate;
    private final JwtProperties jwtProperties;

    public void saveRefreshToken(String userId, String refreshToken) {
        Duration duration = Duration.ofDays(jwtProperties.getRefreshDays());
        redisTemplate.opsForValue().set(
                generateKey(userId),
                refreshToken,
                duration
        );
    }

    public String getRefreshToken(String userId) {
        return redisTemplate.opsForValue().get(generateKey(userId));
    }

    public void deleteRefreshToken(String userId) {
        redisTemplate.delete(generateKey(userId));
    }

    private String generateKey(String userId) {
        return "refresh_token:" + userId;
    }
}
