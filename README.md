# starter-kit

- Spring Boot 4 + JPA + PostgreSQL 초기 세팅용 스타터킷
- 도메인 코드 없음 — 새 프로젝트 시작 시 이 디렉터리 복사 후 이름만 변경

## 구성

| 항목 | 선택 | 이유 |
|---|---|---|
| Spring Boot | 4.1.0 | Initializr 현재 기본값 |
| Java | 21 (toolchain) | LTS, 가상 스레드 사용 |
| DB | PostgreSQL 17 | `compose.yaml` |
| 스키마 | Flyway | `ddl-auto: validate` — 스키마는 마이그레이션으로만 변경 |
| 테스트 | Testcontainers | 실제 PostgreSQL로 검증, H2 대체 금지 |
| 기타 | Actuator, Validation, Lombok, Docker Compose 지원 | |

## 실행

```bash
./gradlew bootRun          # compose.yaml의 postgres를 자동으로 띄우고 앱 실행 (Docker 필요)
```

- Docker Compose 자동 기동 끄기: `SPRING_DOCKER_COMPOSE_ENABLED=false ./gradlew bootRun`
  - 이 경우 DB 접속 정보는 `application.yml`의 `DB_URL` / `DB_USERNAME` / `DB_PASSWORD` 따름

```bash
./gradlew test             # Testcontainers로 PostgreSQL 컨테이너를 띄운다 (Docker 필요)
./gradlew bootTestRun      # 앱을 Testcontainers DB에 붙여서 실행 (일회성 DB로 개발할 때)
```

## 동작 확인 (샘플 API)

- `sample` 패키지: 골격이 끝까지 통하는지 보여주는 용도, **새 프로젝트에서는 삭제**

```bash
curl localhost:8080/actuator/health
curl -s -X POST localhost:8080/api/samples \
  -H 'Content-Type: application/json' -d '{"name":"커피","amount":4500}'
curl -s localhost:8080/api/samples
curl -s localhost:8080/api/samples/999      # 404 + NOT_FOUND
```

```jsonc
// 성공
{"success":true,"data":{"id":1,"name":"커피","amount":4500.00,"createdAt":"2026-08-20T22:26:05.184685"}}
// 검증 실패 (400)
{"success":false,"error":{"code":"VALIDATION_FAILED","message":"amount: ..., name: 공백일 수 없습니다"}}
// 없는 리소스 (404)
{"success":false,"error":{"code":"NOT_FOUND","message":"샘플(id=999)를 찾을 수 없습니다."}}
```

지우는 방법:

```bash
rm -rf src/main/java/com/example/starterkit/sample \
       src/test/java/com/example/starterkit/sample \
       src/main/resources/db/migration/V1__create_sample.sql
```

## 구조

```
src/main/java/com/example/starterkit/
├── StarterKitApplication.java
└── common/
    ├── ApiResponse.java          공통 응답 래퍼 { success, data, error }
    ├── PageResponse.java         페이지네이션 응답 고정 포맷
    ├── BaseEntity.java           createdAt / updatedAt
    ├── JpaAuditingConfig.java    @EnableJpaAuditing (메인 클래스와 분리)
    ├── BusinessException.java    상태코드 + 에러코드를 들고 다니는 도메인 예외
    └── GlobalExceptionHandler.java
src/main/resources/
├── application.yml               공통 + local 프로파일
└── db/migration/                 Flyway: V1__create_sample.sql (샘플)
src/test/java/com/example/starterkit/
├── TestcontainersConfiguration.java   PostgreSQLContainer + @ServiceConnection
├── TestStarterKitApplication.java     bootTestRun 진입점
├── StarterKitApplicationTests.java    컨텍스트 로딩
└── sample/
    ├── SampleRepositoryTest.java      @DataJpaTest + 실제 PostgreSQL
    └── SampleControllerTest.java      @WebMvcTest + MockMvcTester
```

- 계층은 레이어드, 패키지는 기능 단위로 분리
- `com.example.starterkit.<도메인>/` 안에 Entity, Repository, Service, Controller, `dto/`

## 새 프로젝트로 복사할 때

```bash
cp -r starter-kit ../my-project && cd ../my-project
rm -rf .git build .gradle
```

1. `settings.gradle`의 `rootProject.name`
2. `build.gradle`의 `group`, `description`
3. 패키지 `com.example.starterkit` → 새 패키지 (IDE의 Refactor > Rename 사용)
4. `application.yml`의 `spring.application.name`
5. `compose.yaml`의 DB 이름/계정

## 규칙

- 생성자 주입만 사용, 필드 주입(`@Autowired` 필드) 금지
- 엔티티를 컨트롤러에 노출 금지, 요청/응답은 record DTO
- 비즈니스 로직은 Service에, Controller는 얇게
- `@Transactional`은 최소 범위, 조회는 `readOnly = true`
- 금액은 `BigDecimal` + `numeric(19,2)`, `double`/`float` 금지
  - 엔티티 진입 시점에 `setScale(2, HALF_UP)`으로 고정 (`Sample` 참고) — 안 그러면 방금 생성한 응답은 `1000.5`, DB에서 다시 읽은 응답은 `1000.50`으로 불일치
  - JS 클라이언트에서 정밀도가 문제되면 문자열 직렬화(`@JsonFormat(shape = STRING)`) 검토
- 스키마 변경은 반드시 Flyway 마이그레이션, `ddl-auto`를 `update`로 변경 금지
- Actuator는 필요한 엔드포인트만 오픈

## 검증 상태

`./gradlew test` 5건 통과 (컨텍스트 로딩 1, `@DataJpaTest` 2, `@WebMvcTest` 2),
`./gradlew bootRun` 후 위 curl 시나리오 전부 실행 확인 — Boot 4.1.0 / Corretto 21 / PostgreSQL 17.11

## 다음에 붙일 것 (필요해질 때)

- Spring Security — 외부에 노출하는 순간
- QueryDSL 또는 JOOQ — 동적 쿼리가 늘어나면
- `spring-boot-starter-data-redis` — 캐시
- CI (GitHub Actions): `./gradlew build`는 Docker가 있는 러너 필요
