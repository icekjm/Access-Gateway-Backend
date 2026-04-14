package com.kjm.authgate.auth.service;


import com.kjm.authgate.auth.dto.AuthJoinUserReqDTO;
import com.kjm.authgate.auth.dto.LoginRequest;
import com.kjm.authgate.auth.dto.PreTokenResponse;
import com.kjm.authgate.auth.vo.AuthJoinUserResVO;

public interface AuthService {
    //TokenResponse login(LoginRequest loginRequest);
    PreTokenResponse preLogin(LoginRequest loginRequest);

    String refreshAccessToken(String refreshToken);

    AuthJoinUserResVO joinAccessCloud(AuthJoinUserReqDTO dto);

    void saveCode(String phoneNumber, String code);

    void sendSms(String userId, String phoneNumber, String smsCode);

    void sendEmail(String userId, String address, String code);

    boolean verifyCode(String phone, String code);
}
