# async-cache-practice

비동기·캐시 복습 프로젝트입니다. 돌아가기는 하지만 느리고, 몰리면 틀리는 **강좌 신청 API**를 한 단계씩 고칩니다.

단계마다의 요구사항·스타터 코드·확인 방법·정답 코드는 수업 교안의 「비동기·캐시 복습 프로젝트 — 강좌 신청 API」 페이지에 있습니다.

| 브랜치·태그 | 들어 있는 것 |
| --- | --- |
| `main` | 시작 코드(Stage 0). 강좌 목록·상세·제목 바꾸기·신청 API, 실습용 강좌 세 개, k6 파일 |
| `answer-stage-1` … `answer-stage-7` | 각 단계를 끝낸 정답 코드 |
| `answer-stage-8` | 선택 단계까지 끝낸 정답 코드 |
| `answer` | 마지막 단계까지 끝낸 코드. 커밋 하나가 단계 하나입니다 |

## 단계

| 단계 | 쓰는 기술 | 하는 일 |
| --- | --- | --- |
| 1 | `@Async`와 스레드 풀 | 알림을 다른 스레드에 맡겨 신청 응답을 먼저 보냅니다 |
| 2 | 이벤트 | 신청이 커밋된 뒤에만 알림을 보냅니다 |
| 3 | 비동기 예외·재시도 | 실패한 알림을 로그로 남기고, 잠깐 바쁜 것은 다시 보냅니다 |
| 4 | `CompletableFuture` | 평점과 후기를 함께 묻고, 실패하거나 늦으면 대신 쓸 값으로 채웁니다 |
| 5 | 캐시·Redis | 강좌 상세를 Redis에 기억하고, 바뀌면 지웁니다 |
| 6 | `synchronized` | 50명이 한꺼번에 신청해도 정원 30명을 지킵니다 |
| 7 | `@Scheduled` | 보낼 알림을 DB에 적어 두고 스케줄러가 보냅니다 |
| 8 (선택) | Redis Sorted Set | 많이 신청한 강좌의 순위를 보여 줍니다 |

## 실행

PostgreSQL에 데이터베이스를 하나 만듭니다.

```sql
CREATE DATABASE async_cache;
```

접속 정보는 `src/main/resources/application.yml` 에 있습니다(사용자 `postgres`, 비밀번호 `postgres`). 본인 비밀번호가 다르면 `password` 줄을 고칩니다.

```shell
./gradlew bootRun        # Windows: gradlew.bat bootRun
```

Stage 5부터는 Redis가 필요합니다.

```shell
docker run -d --name course-redis -p 6379:6379 redis:7.4
```

부하 테스트는 앱을 켠 뒤 프로젝트 폴더에서 실행합니다.

```shell
docker compose -f load/compose.yaml run --rm k6 run detail.js   # 10명이 10초 동안 상세 보기
docker compose -f load/compose.yaml run --rm k6 run enroll.js   # 50명이 한꺼번에 신청
```
