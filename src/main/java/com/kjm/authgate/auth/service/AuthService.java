package com.kjm.authgate.auth.service;


import com.kjm.authgate.auth.dto.AuthJoinUserReqDTO;
import com.kjm.authgate.auth.dto.LoginRequest;
import com.kjm.authgate.auth.dto.PreTokenResponse;
import com.kjm.authgate.auth.dto.TokenResponse;
import com.kjm.authgate.auth.vo.AuthJoinUserResVO;

public interface AuthService {
    TokenResponse login(LoginRequest loginRequest);
    PreTokenResponse preLogin(LoginRequest loginRequest);
    String refreshAccessToken(String refreshToken);
    AuthJoinUserResVO joinAccessCloud(AuthJoinUserReqDTO dto);
    public void saveCode(String phoneNumber, String code);
    public void sendSms(String userId, String phoneNumber, String smsCode);
    public void sendEmail(String userId, String address, String code);
    public boolean verifyCode(String phone, String code);
}
