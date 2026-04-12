package com.kjm.authgate.auth.token;

public interface RefreshTokenService {
    public void saveRefreshToken(String userId, String refreshToken);
    public String getRefreshToken(String userId);
    public void deleteRefreshToken(String userId);
}
