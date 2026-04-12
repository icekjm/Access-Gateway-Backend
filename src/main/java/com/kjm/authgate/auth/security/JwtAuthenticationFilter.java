package com.kjm.authgate.auth.security;

import com.kjm.authgate.auth.jwt.JwtService;
import com.kjm.authgate.exception.JwtValidationException;
import com.kjm.authgate.user.domain.Role;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;


/**
 * JWT 액세스 토큰을 검증하여 SecurityContext에 인증 정보를 세팅하는 필터.
 * - 성공: SecurityContextHolder 에 인증 객체 세팅 후 체인 계속
 * - 실패: AuthenticationEntryPoint 로 위임하여 401 JSON 응답
 *
 * 주의:
 * - 컨트롤러에 도달하기 이전 단계이므로 @RestControllerAdvice 로는 잡히지 않음.
 *   따라서 실패 흐름은 반드시 AuthenticationEntryPoint 를 통해 처리해야 함.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final AuthenticationEntryPoint authenticationEntryPoint;
    private final RedisTemplate<String, String> redisTemplate;

    public JwtAuthenticationFilter(JwtService jwtService, AuthenticationEntryPoint authenticationEntryPoint, RedisTemplate<String, String> redisTemplate) {
        this.jwtService = jwtService;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.redisTemplate = redisTemplate;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        //프리플라이트 요청은 필터 생략
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        String uri = request.getRequestURI();

        // permitAll 엔드포인트는 필터 스킵
        if (uri.equals("/auth/prelogin")
            || uri.equals("/auth/cloudJoinAccess")
            || uri.equals("/auth/refresh")
            || uri.equals("/auth/sendCode")
            || uri.equals("/auth/verifyCode")
//            || uri.startsWith("/twofa/")
        ) {
            return true;
        }

        // 그 외: 토큰이 없으면 그냥 통과시키고, 있으면 검증 → 기본값 false
        return false;
    }

    //참고로 아래 filterChain은 VirtualFilterChain을 의미함
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // 이미 인증돼 있으면 스킵 (예: 앞선 필터에서 세팅했거나, 다른 인증 전략 사용 시)
        if(SecurityContextHolder.getContext().getAuthentication() != null) {
            filterChain.doFilter(request, response);
            return;
        }

        //토큰 추출
        String token = resolveToken(request);

        // 토큰 없으면 다음 필터로 (permitAll 경로는 통과, 그 외는 이후 인가 단계에서 401/403)
        if(!StringUtils.hasText(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {

            //검증 및 클레임
            Claims claims = jwtService.verifyAndGetClaims(token);

            String tokenUse = claims.get("token_use", String.class);
            //보호 API에서 PREAUTH로 접근하면 즉시 401 띄우기
            if("PREAUTH".equals(tokenUse)) {
                authenticationEntryPoint.commence(
                        request,
                        response,
                        new JwtValidationException("2FA required")
                );
                return;
            }


            //주체/권한
            String userId = jwtService.getSubject(claims);
            List<String> roles = jwtService.getRoles(claims);  // ["ADMIN", "USER"]

            //문자열 -> Role enum 변환
            List<Role> roles2 = roles.stream()
                    .filter(StringUtils::hasText)
                    .map(Role::valueOf) // "ADMIN" → Role.ADMIN
                    .toList();

            // Role enum → 권한 객체로 변환 (ROLE_ 접두어는 Role.getKey()에 이미 포함되어 있음
            Collection<SimpleGrantedAuthority> authorities = roles2.stream()
                    .map(role -> new SimpleGrantedAuthority(role.getKey())) // "ROLE_ADMIN"
                    .collect(Collectors.toUnmodifiableList());

            // 인증 토큰 생성
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userId, null, authorities);
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            //컨텍스트에 세팅
            SecurityContextHolder.getContext().setAuthentication(authentication);

            //다음필터를 호출함
            //참고로 아래 filterChain은 VirtualFilterChain을 의미함
            filterChain.doFilter(request, response);


        } catch(JwtValidationException ex) {
            // 서명 위조/만료/형식오류 등 → JSON 401 응답
            SecurityContextHolder.clearContext();
            authenticationEntryPoint.commence(request, response, ex);
            System.out.println("JWT 검증실패 테스트용: " + ex.getMessage());

        } catch(Exception ex) {
            // 예기치 못한 오류도 동일하게 401 처리 (민감 정보 노출 금지)
            SecurityContextHolder.clearContext();

            authenticationEntryPoint.commence(
                    request,
                    response,
                    new JwtValidationException("Invalid JWT", ex)
            );
            System.out.println("JWT 검증실패 테스트용: " + ex.getMessage());
        }
    }


    /**
     * Authorization 헤더(Bearer) 우선, 없으면 쿼리스트링 access_token (선택) 지원.
     * 필요 시 쿠키에서 꺼내는 로직을 추가할 수 있음.
     */
    private String resolveToken(HttpServletRequest request) {
        String bearer = request.getHeader(HttpHeaders.AUTHORIZATION);
        if(StringUtils.hasText(bearer) && bearer.startsWith("Bearer ")) {
            return bearer.substring(7).trim();
        }

        // (선택) 쿼리 파라미터로도 허용하고 싶다면 유지
        String qsToken = request.getParameter("access_token");
        if(StringUtils.hasText(qsToken) ) {
            return qsToken.trim();
        }

        return null;
    }

}
