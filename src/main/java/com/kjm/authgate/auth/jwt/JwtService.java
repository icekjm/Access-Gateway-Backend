package com.kjm.authgate.auth.jwt;

import com.kjm.authgate.exception.JwtValidationException;
import com.kjm.authgate.user.domain.Role;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;


@Component
public class JwtService {

    private static final long CLOCK_SKEW_SECONDS = 60; // 시계 오차 허용(1분)

    private final JwtProperties jwtProperties;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    private Key key() {
        byte[] keyBytes = Base64.getDecoder()
                .decode(jwtProperties.getSecret());
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // -------------------- PreAuthToken 발급 -----------------------------------
    public String generatePreAuthToken(String userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("token_use", "PREAUTH");
        claims.put("mfa", false);

        Date now = new Date();
        Date exp = new Date(now.getTime() + 5 * 60 * 1000L); // 5분

        return Jwts.builder()
                .setIssuer(jwtProperties.getIssuer())
                .setAudience(jwtProperties.getAudience())
                .setSubject(userId)
                .addClaims(claims)
                .setIssuedAt(now)
                .setExpiration(exp)
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    // -------------------- 발급 --------------------
    public String generateAccessToken(String userId, Collection<Role> roles) {
        Instant now = Instant.now();

        List<String> roleNames = roles == null
                ? List.of()
                : roles.stream()
                        .map(Role::name)
                        .toList();

        return Jwts.builder()
                .setSubject(userId)
                .claim(ClaimsKeys.ROLES, roleNames)
                .claim("token_use", "ACCESS")
                .setIssuer(jwtProperties.getIssuer())
                .setAudience(jwtProperties.getAudience())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plus(jwtProperties.getAccessMinutes(), ChronoUnit.MINUTES)))
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

//    public String generateRefreshToken(String userId) {
//        Instant now = Instant.now();
//
//        return Jwts.builder()
//                .setSubject(userId)
//                .claim("token_use", "REFRESH")
//                .setIssuer(jwtProperties.getIssuer())
//                .setAudience(jwtProperties.getAudience())
//                .setIssuedAt(Date.from(now))
//                .setExpiration(Date.from(now.plus(jwtProperties.getRefreshDays(), ChronoUnit.DAYS)))
//                .signWith(key(), SignatureAlgorithm.HS256)
//                .compact();
//    }

    public String generateRefreshToken(String userId, Collection<Role> roles) {
        Instant now = Instant.now();

        List<String> roleNames = roles == null
                ? List.of()
                : roles.stream()
                .map(Role::name)
                .toList();

        return Jwts.builder()
                .setSubject(userId)
                .claim(ClaimsKeys.ROLES, roleNames)
                .claim("token_use", "REFRESH")
                .setIssuer(jwtProperties.getIssuer())
                .setAudience(jwtProperties.getAudience())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plus(jwtProperties.getRefreshDays(), ChronoUnit.DAYS)))
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    // -------------------- 검증(액세스/리프레시 공통 진입점) --------------------
    /**
     * 토큰을 파싱/검증하고 Claims를 반환.
     * - 서명/만료/issuer 검증 (JJWT)
     * - aud 검증 (수동)
     * 실패 시 JwtValidationException 던짐.
     */
    public Claims verifyAndGetClaims(String token) {
        try {
            Claims body = Jwts.parserBuilder()
                    .setSigningKey(key())
                    .requireIssuer(jwtProperties.getIssuer())
                    .setAllowedClockSkewSeconds(CLOCK_SKEW_SECONDS)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            //aud(대상) 수동검증
            if(body.getAudience() == null || !body.getAudience().equals(jwtProperties.getAudience())){
                throw new JwtValidationException("Invalid audience");
            }
            return body;

        } catch(ExpiredJwtException e) {
            //만료
            throw new JwtValidationException("Token expired", e);
        } catch (UnsupportedJwtException | MalformedJwtException | SecurityException | IllegalArgumentException e) {
            //형식오류, 서명위조, null등
            throw new JwtValidationException("Invalid JWT", e);
        }
    }

    // -------------------- 유틸 --------------------
    public String getSubject(Claims claims) {
        return claims.getSubject();
    }

    // roles 클레임을 안전하게 List<String>으로 변환
    @SuppressWarnings("unchecked")
    public List<String> getRoles(Claims claims) {
        Object v = claims.get(ClaimsKeys.ROLES);
        if (v == null) return List.of();
        if( v instanceof Collection<?>) {
            List<String> out = new ArrayList<>();
            for (Object o : (Collection<?>) v) {
                if(o != null) out.add(o.toString());
            }
            return Collections.unmodifiableList(out);
        }
        // 단일 문자열로 들어온 경우 대비
        return List.of(v.toString());
    }

    //만료시간 추출메서드
    public long getExpiration(String token) {
        Claims claims = verifyAndGetClaims(token);
        Date expiration = claims.getExpiration();
        return expiration.getTime() - System.currentTimeMillis();
    }


}
