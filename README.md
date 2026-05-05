# Access Gateway Backend

Spring Boot 기반의 통합 기능(서비스) 접근 게이트웨이 백엔드
서버입니다.                                                                                                                                                                             
JWT 기반의 인증과 SMS/이메일을 통한 2단계 인증(Two Factor Authentication)을 지원하며,  
다중 데이터소스 연결 및 Redis 기반 토큰/인증코드 관리를 포함합니다.

기존 포트폴리오의 인증 시스템을 단순 개선하는 수준을 넘어,  
PostgreSQL + JPA 기반으로 데이터 구조와 인증 아키텍처를 재설계하고  
전체 시스템을 처음부터 재구축한 프로젝트입니다.

---

## 진행중인 작업

- 2026-05-05 게시글 상세화면에서 수정 API 진행중 ~

## 완료 작업

- 2026-05-05 게시글 상세 조회 API 개발
    - Board + FnInfo: QueryDSL JOIN 쿼리로 단일 조회 (cmct DB)
    - applyStatus: 별도 쿼리로 분리 조회 (authsys DB, 크로스 DB JOIN 불가)
    - 상세 전용 응답 VO BoardDetailResVO 신규 생성 (BoardListItemVO 재사용 X)
    - BoardListItemVO에서 content 제거 (목록/상세 역할 분리)
- 2026-04-21 ApplyStatus enum 추가 (WAITING/APPROVED/REJECTED → 한글 상태명으로 변환), 게시글 목록 조회 시 applyStatusNm enum 기반으로 세팅
- 2026-04-15 QueryDSL 의존성 추가 및 게시판 목록 조회 API 완료 (동적 검색 + 페이징)
- 2026-04-14 게시판 새 글 작성 API 개발 완료, RoutingDataSource 제거 → CmctDataSourceConfig / AuthDataSourceConfig 분리 직접 연결 방식으로 변경
- 2026-04-13 사용자, 게시판, 기능(서비스) 테이블에 대한 ERD 설계 및 관계 정의
- 2026-04-12 REST API 호출방식으로 변경(/frm)

## 예정 작업

로그인 성공이력, 실패이력, 승인처리 및 실패처리등을 포함한 관리자화면 개발 예정

---

## 기술 스택

| 분류        | 기술                                 |
  |-----------|------------------------------------|
| Language  | Java 17                            |
| Framework | Spring Boot 3.3.2                  |
| Security  | Spring Security, JWT (JJWT 0.11.5) |
| Database  | PostgreSQL                         |
| ORM       | JPA (Hibernate), QueryDSL 5.0.0    |
| Cache     | Redis                              |
| SMS       | Nurigo SDK                         |
| Email     | Spring Mail (SMTP)                 |
| Logging   | Logback, Log4jdbc                  |
| Build     | Maven                              |

  ---

## 주요 기능

### 인증 (Auth)

- 접근권한신청(회원가입 기능과 동일)
- 2단계 인증 로그인 플로우
    - 1단계: ID/PW 검증 후 Pre-Auth Token 발급
    - 2단계: SMS 또는 이메일 인증코드 발송 및 검증
    - 인증 완료 후 Access Token + Refresh Token 발급
- JWT 토큰 재발급 (Refresh)
- 로그아웃 (Redis에서 Refresh Token 삭제)

### 토큰 구조

| 토큰 종류         | 유효시간 | 용도               |
  |---------------|------|------------------|
| PreAuth Token | 5분   | 2FA 진행 중 임시 인증   |
| Access Token  | 15분  | API 호출 인증        |
| Refresh Token | 14일  | Access Token 재발급 |

### 다중 데이터소스

- `cmct`: 기능(서비스) 정보 및 게시판 관리 DB (`CmctDataSourceConfig`)
- `authsys`: 사용자 인증 DB (`AuthDataSourceConfig`)
- 각 DataSource를 독립적으로 직접 연결 (RoutingDataSource 미사용)

---

## API 엔드포인트

### Auth (`/auth`)

| Method | URL                     | 설명                          | 인증 필요          |
  |--------|-------------------------|-----------------------------|----------------|
| POST   | `/auth/cloudJoinAccess` | 회원가입 (접근 권한 신청)             | X              |
| POST   | `/auth/prelogin`        | 1단계 로그인 (Pre-Auth Token 발급) | X              |
| POST   | `/auth/sendCode`        | 인증코드 발송 (SMS / 이메일)         | X              |
| POST   | `/auth/verifyCode`      | 인증코드 검증 및 최종 토큰 발급          | Pre-Auth Token |
| POST   | `/auth/refresh`         | Access Token 재발급            | Refresh Token  |
| POST   | `/auth/logout`          | 로그아웃                        | Access Token   |

### Board (`/board`)

| Method | URL            | 설명                      | 인증 필요        |
  |--------|----------------|-------------------------|--------------|
| POST   | `/board/posts` | 게시글 작성                  | Access Token |
| GET    | `/board/posts` | 게시글 목록 조회 (동적 검색 + 페이징) | Access Token |

### Form (`/frm`)

| Method | URL                     | 설명            |
  |--------|-------------------------|---------------|
| GET    | `/frm/functions`        | 기능 목록 조회      |
| GET    | `/frm/functions/{fnNo}` | 기능 상세 조회      |
| GET    | `/frm/loginInfo`        | 로그인 페이지 정보 로드 |
| DELETE | `/frm/session`          | 세션/쿠키 초기화     |

  ---

## 로그인 플로우

1. POST /auth/prelogin
   → ID/PW 검증 → PreAuth Token 발급
2. POST /auth/sendCode
   → 인증코드 생성 → Redis 저장(3분) → SMS or 이메일 발송
3. POST /auth/verifyCode  (Header: Bearer )
   → 인증코드 일치 여부 확인
   → Access Token + Refresh Token 발급
   → Refresh Token Redis 저장

  ---

## 환경 설정

`src/main/resources/application.properties`에 아래 값들을 설정해야 합니다.

  ```properties
server.port=8081
spring.application.name=
spring.main.allow-bean-definition-overriding=
spring.servlet.multipart.enabled=
spring.servlet.multipart.max-file-size=
spring.servlet.multipart.max-request-size=
#메일설정
spring.mail.host=
spring.mail.port=
spring.mail.properties.mail.smtp.auth=
spring.mail.properties.mail.smtp.starttls.enable=
mail.template.path=
mail.template.addr=
mail.template.sender=
#2fa인증 기본 설정
sms.sender=
sms.request.base.url=
sms.api.key=
sms.api.secret=
# Redis 기본 설정
spring.data.redis.host=
spring.data.redis.port=
#JWT설정
jwt.issuer=
jwt.audience=
jwt.secret=
jwt.access-minutes=15
jwt.refresh-days=14
#cmct
spring.datasource.cmct.poolname=
spring.datasource.cmct.jdbc=
spring.datasource.cmct.url=
spring.datasource.cmct.username=
spring.datasource.cmct.password=
#authsys
spring.datasource.authsys.poolname=
spring.datasource.authsys.jdbc=
spring.datasource.authsys.url=
spring.datasource.authsys.username=
spring.datasource.authsys.password=
# JPA
spring.jpa.hibernate.ddl-auto=
spring.jpa.show-sql=
spring.jpa.properties.hibernate.format_sql=
spring.jpa.properties.hibernate.dialect=
spring.jpa.open-in-view=
```

  ---
실행 방법

# 의존성 설치 및 빌드

./mvnw clean install

# 실행

./mvnw spring-boot:run

▎ Java 17 이상, Redis, PostgreSQL이 사전에 실행 중이어야 합니다.

  ---
보안 정책

- /auth/** : Stateless + JWT 필터 적용
- /frm/**, /twofa/** : 세션 기반
- 그 외 엔드포인트 : Stateless, 인증 필요
- 비밀번호: BCrypt 암호화
- CORS: http://localhost:3000 허용 (개발 환경 기준)

  ---

라이선스

./LICENSE 파일을 참고하세요.

  ---
  
 