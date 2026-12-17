# UnityChessAPI

[UnityChess](https://github.com/HyunDewS/UnityChess) 온라인 체스의 **계정 · 대국 결과 · ELO** API입니다. Spring Boot와 PostgreSQL로 만들었고, [게임 서버](https://github.com/HyunDewS/UnityChessServ)가 이 API를 호출합니다.

시연 영상: https://youtu.be/aNNcYJQzadI

```mermaid
flowchart LR
    S["UnityChessServ<br/>(C# 게임 서버)"] -- "HTTP 8888<br/>JSON + JWT" --> A["UnityChessAPI"]
    A -- "JPA" --> D[("PostgreSQL<br/>users · game_records")]
```

## API

| 메서드 | 경로 | 인증 | 설명 |
| --- | --- | --- | --- |
| POST | `/api/users/signup` | 없음 | 회원가입 (비밀번호는 BCrypt 해시로 저장) |
| POST | `/api/users/login` | 없음 | 로그인, JWT 발급 |
| POST | `/api/users/logout` | JWT | 로그아웃 |
| GET | `/api/users/me` | JWT | 토큰의 사용자 ID 확인 |
| POST | `/api/games/result` | JWT | 대국 결과 저장, 두 유저 ELO 갱신, 변동 반환 |
| GET | `/api/games/history?limit=N` | JWT | 내 최근 대국 목록 (상대, 결과, 사유, ELO 변동, 기보) |

## 설계

### 대국 결과와 ELO를 한 트랜잭션으로
결과 저장, 두 유저의 ELO와 승/패/무 갱신, 대국 기록 저장을 한 트랜잭션에서 처리합니다. 요청한 사용자가 그 대국의 참가자인지도 확인합니다.

### 동시성: 잠금 순서 고정
두 유저의 행을 `PESSIMISTIC_WRITE`로 잠그고, 항상 유저 ID 순서로 잠가 서로 반대 순서로 잠그는 교착을 막습니다.

### ELO
`EloCalculator`는 프레임워크에 의존하지 않는 순수 계산 클래스입니다. K=32, 두 사람의 변동 합은 0, 최저 레이팅 100입니다.

### 비밀값은 저장소 밖에
JWT 서명 키와 DB 비밀번호는 코드나 `application.properties`에 두지 않습니다. 환경변수(`JWT_SECRET`, `DB_PASSWORD`) 또는 git에서 제외된 `secrets.properties`에서 읽고, 키가 없거나 32바이트보다 짧으면 시작 단계에서 이유를 알리고 멈춥니다.

## 데이터

| 테이블 | 주요 컬럼 |
| --- | --- |
| `users` | 아이디, 닉네임, 비밀번호 해시, `elo_rating`(시작 1200), `win_count`, `lose_count`, `draw_count`, 가입 시각 |
| `game_records` | 백/흑 유저, 결과(`WHITE_WIN` · `BLACK_WIN` · `DRAW`), 종료 사유, 수 개수, 기보(SAN), 양쪽 ELO 전/후, 대국 시각 |

테이블은 JPA가 실행 시 만듭니다 (`ddl-auto=update`).

## 실행

1. PostgreSQL에 `UnityChess` 데이터베이스를 만듭니다.
2. `secrets.properties.example`을 `secrets.properties`로 복사하고 값을 넣습니다.
   ```properties
   jwt.secret=32바이트 이상 임의 문자열   # 예) openssl rand -base64 48
   spring.datasource.password=DB 비밀번호
   ```
3. JDK 17로 `./gradlew bootRun` → `localhost:8888`

## 기술 스택

Java 17 · Spring Boot 4 · Spring Security (JWT, jjwt 0.11) · Spring Data JPA · PostgreSQL · Gradle

## 테스트

- `EloCalculatorTest` (JUnit 5개): 동점 승리 +16, 동점 무승부 변동 없음, 하수가 고수를 이기면 크게 상승, 두 사람 점수 합 보존, 최저 레이팅 아래로 내려가지 않음
- 실행: `./gradlew test`
