package com.kjm.authgate.auth.impl;

import com.kjm.authgate.auth.dto.AuthJoinUserReqDTO;
import com.kjm.authgate.auth.dto.LoginRequest;
import com.kjm.authgate.auth.dto.PreTokenResponse;
import com.kjm.authgate.auth.dto.TokenResponse;
import com.kjm.authgate.auth.entity.CloudUser;
import com.kjm.authgate.auth.jwt.ClaimsKeys;
import com.kjm.authgate.auth.jwt.JwtService;
import com.kjm.authgate.auth.repository.AuthCloudUserRepository;
import com.kjm.authgate.auth.security.CustomUserPrincipal;
import com.kjm.authgate.auth.service.AuthService;
import com.kjm.authgate.auth.token.RefreshTokenService;

import com.kjm.authgate.auth.vo.AuthJoinUserResVO;
import com.kjm.authgate.exception.BadRequestException;
import com.kjm.authgate.exception.ConflictException;
import com.kjm.authgate.exception.InternalServerException;
import com.kjm.authgate.frm.impl.FrmFnServiceImpl;
import com.kjm.authgate.user.domain.Role;

import io.jsonwebtoken.Claims;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import net.nurigo.sdk.NurigoApp;
import net.nurigo.sdk.message.exception.NurigoMessageNotReceivedException;
import net.nurigo.sdk.message.model.Message;
import net.nurigo.sdk.message.service.DefaultMessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.redis.core.RedisTemplate;

import org.springframework.mail.javamail.JavaMailSender;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Service("AuthService")
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    @Value("${sms.sender}")
    private String senderNumber;

    @Value("${sms.request.base.url}")
    private String reqURL;

    @Value("${sms.api.key}")
    private String apiKey;

    @Value("${sms.api.secret}")
    private String apiSecret;

    @Value("${mail.template.path}")
    private String templatePath;

    @Value("${mail.template.addr}")
    private String templateAddr;

    @Value("${mail.template.sender}")
    private String templateSender;

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final AuthCloudUserRepository authCloudUserRepository;
    private final RedisTemplate<String, String> redisTemplate;
    private final JavaMailSender mailSender;

    Logger logger = LoggerFactory.getLogger(FrmFnServiceImpl.class);

    public PreTokenResponse preLogin(LoginRequest loginRequest) {
        Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUserId(), loginRequest.getPassword()));

        // 승인여부 체크
        CustomUserPrincipal principal = (CustomUserPrincipal) auth.getPrincipal();
        CloudUser user = principal.getUser();

        if(!"1".equals(user.getApplyStatus())) {
            throw new DisabledException("승인되지 않는 사용자입니다");
        }

        String preAuthToken = jwtService.generatePreAuthToken(loginRequest.getUserId());

        return PreTokenResponse.builder()
                .mfaRequired(true)
                .preAuthToken(preAuthToken)
                .tokenType("Bearer")
                .build();
    }


    public TokenResponse login(LoginRequest loginRequest) {

        //1.인증시도
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUserId(), loginRequest.getPassword()));

        //2. 사용자 정보 꺼냄
        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        String userId = principal.getUsername(); //CustomUserPrincipal의 getUsername메서드의 리턴값이 userId임
        List<Role> roles = principal.getAuthorities().stream() // [SimpleGrantedAuthority("ROLE_ADMIN")]
                .map(GrantedAuthority::getAuthority) // ["ROLE_ADMIN"]
                .map(auth -> auth.replace("ROLE_", "")) // ["ADMIN"]
                .map(Role::valueOf) // [ROLE.ADMIN]
                .collect(Collectors.toUnmodifiableList());

        // 3. 토큰 발급
        String accessToken = jwtService.generateAccessToken(userId, roles);
        //String refreshToken = jwtService.generateRefreshToken(userId);
        String refreshToken = jwtService.generateRefreshToken(userId, roles);

        // 4. Refresh 토큰 저장 (옵션: Redis에 저장)
        refreshTokenService.saveRefreshToken(userId, refreshToken); //← 레디스 로직도 구현해야함

        return TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .build();

    }

    public String refreshAccessToken(String refreshToken) {
        Claims claims = jwtService.verifyAndGetClaims(refreshToken);

        String tokenUse = claims.get("token_use", String.class);
        if(!"REFRESH".equals(tokenUse)) {
            throw new IllegalArgumentException("유효한 refresh token이 아닙니다.");
        }

        String userId = claims.getSubject();

        String savedRefreshToken = refreshTokenService.getRefreshToken(userId);
        if(savedRefreshToken == null) {
            throw new IllegalArgumentException("저장된 refresh token이 없습니다.");
        }

        if(!savedRefreshToken.equals(refreshToken)) {
            throw new IllegalArgumentException("Redis에 저장된 refresh token과 일치하지 않습니다.");
        }

        List<String> roleNames = claims.get(ClaimsKeys.ROLES, List.class);

        Collection<Role> roles = roleNames.stream()
                .map(Role::valueOf)
                .toList();

        return jwtService.generateAccessToken(userId, roles);


    }

    //접근권한신청
    @Override
    @Transactional("authTransactionManager")
    public AuthJoinUserResVO joinAccessCloud(AuthJoinUserReqDTO dto) {

        if (authCloudUserRepository.existsByUserId(dto.getUserId())) {
            throw new ConflictException("이미 사용중인 아이디입니다");
        }

        String encodedPwd = passwordEncoder.encode(dto.getPwd());

        CloudUser entity = CloudUser.builder()
                .userId(dto.getUserId())
                .userPw(encodedPwd)
                .userNm(dto.getUserName())
                .phoneNo(dto.getUserPhone())
                .email(dto.getEmailAddress())
                .role(dto.getRole())
                .applyStatus(dto.getApplyStatus())
                .build();

        try {
            authCloudUserRepository.save(entity);
        } catch (DataIntegrityViolationException e) {
            throw new BadRequestException("요청 값이 유효하지 않습니다. 입력값을 다시 확인해주세요");
        } catch (DataAccessException e) {
            throw new InternalServerException("시스템 오류로 가입에 실패했습니다. 잠시 후 다시 시도하세요");
        }

        return AuthJoinUserResVO.builder()
                .userId(entity.getUserId())
                .createdAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                .build();
    }

    //인증번호 저장
    @Override
    public void saveCode(String conDeviceKey, String code) {
        try {
            String key = "auth:" + conDeviceKey;
            System.out.println("Redis 저장 key = " + key);
            System.out.println("Redis 저장 code = " + code);
            //3분간 유효한 인증코드 저장
            redisTemplate.opsForValue().set(key, code, Duration.ofMinutes(3));
        } catch (DataAccessException e) {
            throw new RuntimeException("Redis 연결 실패", e);
        }
    }

    @Override
    public void sendSms(String userId, String phoneNumber, String smsCode) {
        DefaultMessageService messageService =  NurigoApp.INSTANCE.initialize(apiKey, apiSecret, reqURL);

        // Message 패키지가 중복될 경우 net.nurigo.sdk.message.model.Message로 치환하여 주세요
        Message message = new Message();
        message.setFrom(senderNumber);
        message.setTo(phoneNumber);
        message.setText("인증번호 : " + smsCode);

        try {
            // send 메소드로 ArrayList<Message> 객체를 넣어도 동작합니다!
            messageService.send(message);
        } catch (NurigoMessageNotReceivedException exception) {
            // 발송에 실패한 메시지 목록을 확인할 수 있습니다!
            System.out.println(exception.getFailedMessageList());
            System.out.println(exception.getMessage());
        } catch (Exception exception) {
            System.out.println(exception.getMessage());
        }
    }

    @Override
    public void sendEmail(String userId, String address, String code) {
        try {
            ClassPathResource resource = new ClassPathResource(templatePath);
            String html = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

            //인증코드 삽입
            String finalHtml = html.replace("$CRTFC_NO$", code)
                    .replace("$USER_NAME$", userId)
                    .replace("$SEND_ADDR$", templateAddr)
                    .replace("$SENDER$", templateSender);

            //메일 전송 객체 구성
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");

            helper.setTo(address);
            helper.setSubject("[CLOUD FILE TRANSFER SYSTEM] 이메일 인증번호");
            helper.setText(finalHtml, true);
            helper.setFrom("ADMIN@authgate.co.kr");

            mailSender.send(mimeMessage);

        } catch (Exception e) {
            throw new RuntimeException("이메일 전송 실패", e);
        }
    }


    @Override
    public boolean verifyCode(String phone, String code) {
        String key = "auth:" + phone;

        try{
            String storedCode = redisTemplate.opsForValue().get(key);

            if(storedCode == null) {
                logger.warn("인증코드 없음 | phone={} | key={}", phone, key);
                return false;
            }

            boolean matched = storedCode.equals(code);
            logger.info("인증코드 비교 결과 | phone = {} | 입력값={}, | 저장값={} | 일치여부={}",
                    phone, code, storedCode, matched);
            return matched;
        }catch (DataAccessException e) {
            logger.error("Redis 접근 오류 | phone={} | key={} | 메시지={}", phone, key, e.getMessage(), e);
            throw e;
        }catch(Exception e){
            logger.error("인증번호 검증 중 알 수 없는 예외 발생 | phone={} | 메시지={}", phone, e.getMessage(), e);
            throw new RuntimeException("인증번호 검증 실패", e);
        }
    }


}
