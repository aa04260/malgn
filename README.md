# Malgn CMS REST API 코딩 과제

(주)맑은기술 백엔드 서버 개발자(Java) 코딩 과제 제출용 README입니다.  

---

## 1) 프로젝트 실행 방법

### 1-1. 사전 준비
- **JDK 25** 설치
- **Gradle 8.14버전 이상** 설치 (프로젝트에 Gradle Wrapper(`gradlew`)는 포함되어 있지 않아, 로컬 Gradle 사용)

### 1-2. 실행
IDE에서 Gradle Sync 후 `com.malgn.Application` 실행

### 1-3. 실행 후 확인
- 애플리케이션: `http://localhost:8080`
- H2 Console: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:test`
  - Username: `sa`
  - Password: (빈 값)
- Swagger UI (REST API 문서): `http://localhost:8080/swagger-ui/index.html`

### 1-4. DB 초기화 방식
- 애플리케이션 시작 시 아래 SQL이 자동 실행됩니다.
  - `classpath:db/sql/h2-schema.sql`
  - `classpath:db/sql/h2-data.sql`
- JPA 설정은 `ddl-auto: validate`로 두어, **직접 작성한 스키마 검증** 방식으로 동작합니다.

---

## 2) 구현 내용 (요구사항 기준)

## 2-1. DB Schema 설계 및 구현 (H2)
요구사항의 `Contents` 테이블 스펙을 기반으로 H2 스키마를 직접 작성했습니다.

### 구현 테이블
- `contents`
  - `id`, `title`, `description`, `view_count`, `created_date`, `created_by`, `last_modified_date`, `last_modified_by`
- `users` (로그인/권한 처리를 위한 추가 테이블)
  - `id`, `username`, `password`, `role`

### 설계 포인트
- `contents.id` / `users.id`는 `auto_increment`로 설정해 생성 편의성 확보
- `users.password`는 **BCrypt 해시값** 저장
- `users.role`은 `ADMIN`, `USER` 값 저장

---

## 2-2. 콘텐츠 CRUD API
요구사항의 콘텐츠 CRUD를 모두 구현했습니다.

### 구현 API
- **콘텐츠 추가**: `POST /api/contents`
- **콘텐츠 목록 조회(페이징)**: `GET /api/contents?page={page}&size={size}`
- **콘텐츠 상세 조회**: `GET /api/contents/{contentId}`
- **콘텐츠 수정**: `PUT /api/contents/{contentId}`
- **콘텐츠 삭제**: `DELETE /api/contents/{contentId}`

### 반영 사항
- 목록 조회는 **필수 요구사항인 페이징 처리**를 적용했습니다.
  - `page`, `size` 요청 파라미터 사용
  - `id ASC` 기준 정렬
- 생성/수정 요청 DTO에 대해 `@Valid` 기반 입력값 검증 적용
  - `title` 필수
  - `title` 최대 100자 제한

---

## 2-3. 로그인 기능 (Spring Security)
Spring Security를 사용하여 로그인 기능을 구현했습니다.

### 인증 흐름
1. `POST /api/auth/login` 으로 `username`, `password` 전달
2. `AuthenticationManager` + `UserDetailsService`로 인증 수행
3. 인증 성공 시 **JWT Access Token** 발급 (`HS256` 서명)
4. 이후 인증이 필요한 API 요청에서 Bearer Token 사용

### 권한(Role)
- `ADMIN` (관리자)
- `USER` (사용자)

### 엔드포인트 접근 정책
- **인증 없이 허용**
  - `/api/auth/**` (로그인)
  - `GET /api/contents/**` (목록/상세 조회)
  - Swagger UI / OpenAPI Docs
  - H2 Console
- **인증 필요**
  - `POST /api/contents/**`
  - `PUT /api/contents/**`
  - `DELETE /api/contents/**`

### 계정 정보(아이디/패스워드)
h2-data.sql에 관리자/사용자의 계정 시드 데이터를 추가했습니다.

- **관리자**
  - seed-admin / seed-admin
- **사용자** 
  - seed-user / seed-user
---

## 2-4. 접근 권한 (작성자 본인 / 관리자)
요구사항의 접근 권한 조건을 구현했습니다.

### 정책
- 콘텐츠 **수정/삭제는 작성자 본인만 가능**
- 단, **관리자(ADMIN)는 모든 콘텐츠 수정/삭제 가능**

### 구현 방식
- 서비스 계층(`ContentService`)에서 `Authentication` 정보를 사용해 검사
- 현재 사용자와 `content.createdBy` 비교
- 권한 문자열은 Spring Security 관례에 맞춰 `ROLE_ADMIN` 형태로 판별하도록 처리
  - (JWT 클레임에는 `ADMIN`, `USER` 저장 → Security Converter에서 `ROLE_` prefix 부여)

---

## 2-5. 예외 처리 (가능한 범위 내 구현)
요구사항에 따라 공통 예외 처리를 구현했습니다.

### 적용 내용
- `@RestControllerAdvice` 기반 **전역 예외 처리기** 구현
- 커스텀 예외(`CustomException`) + 에러 코드(`ErrorCode`) 관리
- 공통 에러 응답 포맷(`ApiErrorResponse`) 제공

### 처리 예시
- 콘텐츠 없음 (`404 NOT_FOUND`)
- 입력값 검증 실패 (`400 BAD_REQUEST`)
- 잘못된 JSON 요청 본문 (`400 BAD_REQUEST`)
- 권한 없음 (`403 FORBIDDEN`)
- 인증 필요 (`401 UNAUTHORIZED`)
- 기타 서버 오류 (`500 INTERNAL_SERVER_ERROR`)

---

## 3) 추가 구현 기능 (요구사항 외)

초기 제공 코드 대비, 과제 요구사항 외에 아래 기능을 추가/보완했습니다.

### 3-1. JWT 기반 Stateless 인증 구성
- 세션 대신 JWT 기반으로 동작하도록 `SessionCreationPolicy.STATELESS` 적용
- Spring Security OAuth2 Resource Server(JWT 검증) 구성 추가

### 3-2. Swagger(OpenAPI) 문서화
- `springdoc-openapi` 적용
- Swagger UI에서 로그인/콘텐츠 모든 API 테스트 가능
- Bearer 인증 스키마(`bearerAuth`) 설정

### 3-3. 조회수 증가 로직
- 콘텐츠 상세 조회(`GET /api/contents/{id}`) 시 `view_count` 증가

### 3-4. 시드 데이터 제공
- 테스트 편의를 위해 `contents`, `users` 초기 데이터 삽입
- 사용자 비밀번호는 평문이 아닌 **BCrypt 해시**로 저장

### 3-5. H2 Console / Actuator 접근 편의 설정
- 로컬 확인을 위한 H2 Console 접근 허용
- (Actuator 보안 체인 분리 구성 포함)

---

## 4) 초기 상태 코드 대비 주요 변경 사항

- `auth` 패키지 추가 (로그인 API, JWT 발급)
- `content` 패키지 추가 (엔티티/리포지토리/서비스/컨트롤러/DTO)
- `user` 패키지 추가 (회원 엔티티/리포지토리/UserDetailsService)
- `exception` 패키지 추가 (전역 예외 처리)
- `swagger` 설정 추가 (OpenAPI)
- `JwtConfig` 추가 및 Security 설정 확장
- `application.yml`에 JWT 설정 추가
- `h2-schema.sql`, `h2-data.sql`에 실제 스키마/시드 데이터 구현
- `build.gradle`에 Validation / Swagger / JWT(Resource Server) 의존성 추가

---

## 5) 사용한 AI 도구 또는 참고 자료

### AI 도구
- **ChatGPT**
  - 활용 방식: 구현 중 Spring Security/JWT 설정 방향 점검, 예외 처리 구조 정리, README 문서 정리/문장 다듬기

### 참고 자료
- **Spring 공식 문서** (Spring Boot / Spring Security)
- **참여했던 프로젝트 소스코드 및 문서**

> 외부 자료와 AI 도구는 참고용으로 활용했으며, 과제 요구사항에 맞춰 코드 구조/동작은 직접 수정 및 검증했습니다.

---

