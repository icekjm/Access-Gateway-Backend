package com.kjm.authgate.auth.jwt;

import jakarta.annotation.PostConstruct;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
@Validated
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    @NotBlank
    private String issuer;

    @NotBlank
    private String audience;

    /* 액세스 토큰 만료(분). 실무 권장: 10~15분 */
    @Min(1) @Max(1440)
    private long accessMinutes = 15;

    /* 리프레시 토큰 만료(일). 실무 권장: 7~14일 */
    @Min(1) @Max(60)
    private long refreshDays = 14;

    /* HS256 시크릿(외부 파일에서 주입, 32바이트 이상 권장) */
    @NotBlank
    private String secret;


    //getter and setter
    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }

    public String getAudience() {
        return audience;
    }

    public void setAudience(String audience) {
        this.audience = audience;
    }

    public long getAccessMinutes() {
        return accessMinutes;
    }

    public void setAccessMinutes(long accessMinutes) {
        this.accessMinutes = accessMinutes;
    }

    public long getRefreshDays() {
        return refreshDays;
    }

    public void setRefreshDays(long refreshDays) {
        this.refreshDays = refreshDays;
    }

    // 파워셸에서 아래 명령어를 수행함
    // [Convert]::ToBase64String((1..32 | ForEach-Object {Get-Random -Minimum 0 -Maximum 256}))
    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    @PostConstruct
    void validate() {
//        // issuer 끝에 슬래시 제거(일관성)
//        if(issuer != null && issuer.endsWith("/")) {
//            issuer = issuer.substring(0, issuer.length() - 1);
//        }
//        // HS256 시크릿 최소 길이(바이트 기준) 체크
//        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
//            throw new IllegalStateException("jwt.secret must be at least 32 bytes for HS256");
//        }

        // issuer 끝에 슬래시 제거(일관성)
        if(issuer != null && issuer.endsWith("/")) {
            issuer = issuer.substring(0, issuer.length() - 1);
        }

        // HS256 시크릿 최소 길이(바이트 기준) 체크
        if (secret == null) {
            throw new IllegalStateException("jwt.secret must be at least 32 bytes for HS256");
        }

        byte[] decoded;

        try {
            decoded = Base64.getDecoder().decode(secret);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("jwt.secret must be Base64-encoded", e);
        }

        if(decoded.length < 32) {
            throw new IllegalStateException("jwt.secret must be at least 32 bytes for HS256");
        }

    }
}
