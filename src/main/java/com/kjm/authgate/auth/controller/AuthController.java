package com.kjm.authgate.auth.controller;

import com.kjm.authgate.auth.dto.*;
import com.kjm.authgate.auth.entity.CloudUser;
import com.kjm.authgate.auth.jwt.JwtService;
import com.kjm.authgate.auth.repository.AuthCloudUserRepository;
import com.kjm.authgate.auth.service.AuthService;
import com.kjm.authgate.auth.token.RefreshTokenService;
import com.kjm.authgate.auth.vo.AuthJoinUserResVO;

import com.kjm.authgate.user.domain.Role;

import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final AuthCloudUserRepository authCloudUserRepository;


    @PostMapping("/cloudJoinAccess")
    public ResponseEntity<HashMap<String, Object>> cloudJoinAccess(
            @Valid @RequestBody AuthJoinUserReqDTO authJoinUserReqDTO
    ) {
        HashMap<String, Object> result = new HashMap<>();
        AuthJoinUserResVO vo = null;

        // 추후 아래 동적으로 수정
        vo = authService.joinAccessCloud(authJoinUserReqDTO);

        result.put("success", true);
        result.put("userId", vo.getUserId());
        result.put("createdAt", vo.getCreatedAt());

        return ResponseEntity.ok(result);

    }


    @PostMapping("/prelogin")
    public ResponseEntity<PreTokenResponse> preLogin(@RequestBody LoginRequest request) {
        //아래 로직은 2fa 거치고 나서 쓸 예정임
        //TokenResponse tokenResponse = authService.login(request);
        PreTokenResponse preTokenResponse = authService.preLogin(request);

        return ResponseEntity.ok(preTokenResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String authHeader) {

        // 토큰이 없으면 "이미 로그아웃"으로 보고 OK (프론트 구현 단순)
        if(authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.ok().build();
        }

        String accessToken = authHeader.substring(7);

        try{
            Claims claims = jwtService.verifyAndGetClaims(accessToken);

            String tokenUse = claims.get("token_use", String.class);
            if("PREAUTH".equals(tokenUse)){
                return ResponseEntity.status(401).build();
            }

            String userId = claims.getSubject();

            // 핵심: refresh 60일짜리 토큰을 Redis에서 삭제
            refreshTokenService.deleteRefreshToken(userId);

            return ResponseEntity.ok().build();

        } catch(Exception e) {
            // access가 만료/위조 등이어도 프론트는 토큰 삭제할 테니 OK 처리(실무에서 흔함)
            return ResponseEntity.ok().build();
        }

    }

    @PostMapping("/refresh")
    public ResponseEntity<RefreshTokenResponseDTO> refreshAccessToken(@RequestHeader("Authorization") String authHeader) {

        if(authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Refresh token이 없습니다.");
        }

        String refreshToken = authHeader.substring(7);

        String newAccessToken = authService.refreshAccessToken(refreshToken);

        return ResponseEntity.ok(
                new RefreshTokenResponseDTO(true,  "Access token 재발급 성공", newAccessToken)
        );

    }

    //인증번호 저장 및 전송
    @PostMapping("/sendCode")
    public ResponseEntity<SendCodeResponseDTO> sendCode(@RequestBody SendcodeRequestDTO request) {
        String method = request.getMethod();
        String userId = request.getUserId();
        String conDeviceKey = request.getConDevice();

        String code = String.format("%06d", new Random().nextInt(1_000_000));

        if("email".equals(method)) {
            if( conDeviceKey == null || conDeviceKey.isBlank()) {
                return ResponseEntity.badRequest().body(new SendCodeResponseDTO(false, "이메일 주소를 입력해주세요"));
            }
        } else {
            if( conDeviceKey == null || conDeviceKey.isBlank()) {
                return ResponseEntity.badRequest().body(new SendCodeResponseDTO(false, "휴대폰번호를 입력해주세요"));
            }
        }

        try {
            authService.saveCode(conDeviceKey, code); // 인증번호 저장

            if("sms".equals(method)) {
                authService.sendSms(userId, conDeviceKey, code);
            } else {
                authService.sendEmail(userId, conDeviceKey, code);
            }
        } catch(RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new SendCodeResponseDTO(false, e.getMessage()));
        }

        return ResponseEntity.ok(new SendCodeResponseDTO(true, "인증코드가 전송되었습니다"));
    }

    //인증번호 검증
    @PostMapping("/verifyCode")
    public ResponseEntity<VerifyCodeResponseDTO> verifyCode(@RequestHeader("Authorization") String authHeader,
                                                            @RequestBody VerifyCodeRequestDTO req
    ) {

        try{

            String token = authHeader.replace("Bearer ", "");

            Claims claims = jwtService.verifyAndGetClaims(token);

            //preAuthToken인지 확인
            if(!"PREAUTH".equals(claims.get("token_use", String.class))) {
                return ResponseEntity.status(401).body(new VerifyCodeResponseDTO(false, "Invalid preAuthToken"));
            }

            //2factor 코드 검증
            boolean result = authService.verifyCode(req.getConDevice(), req.getCode());

            if(!result) {
                return ResponseEntity.status(500).body(new VerifyCodeResponseDTO(false, "인증번호가 일치하지 않습니다"));
            }

            CloudUser user = authCloudUserRepository.findByUserId(claims.getSubject())
                    .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));

            List<Role> roles = new ArrayList<>();
            roles.add(Role.valueOf(user.getRole()));

            String accessToken = jwtService.generateAccessToken(claims.getSubject(), roles);
            //String refreshToken = jwtService.generateRefreshToken(claims.getSubject());
            String refreshToken = jwtService.generateRefreshToken(claims.getSubject(), roles);

            // 4. Refresh 토큰 저장 (옵션: Redis에 저장)
            refreshTokenService.saveRefreshToken(claims.getSubject(), refreshToken); //← 레디스 로직도 구현해야함

            return ResponseEntity.ok(new VerifyCodeResponseDTO(
                            true,
                            "인증번호가 확인되었습니다",
                            accessToken,
                            refreshToken
                    )
            );

        } catch(DataAccessException e) {
            return ResponseEntity.status(500).body(new VerifyCodeResponseDTO(false, "Redis 연결 실패"));
        } catch(RuntimeException e) {
            return ResponseEntity.status(500).body(new VerifyCodeResponseDTO(false, "서버 오류로 인증실패"));
        }

    }



}
