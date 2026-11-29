# high-throughput-event-lab

대용량 트래픽, 이벤트 기반 아키텍처, Kafka, 동시성 제어와 모니터링을 직접 실험하고 검증하는 Java/Spring 멀티모듈 프로젝트입니다.

## 핵심 구성

- Java 17, Spring Boot 3.5.16, Gradle 8.14.3, Lombok
- Spring MVC + 필요한 동기 서비스 조회에 한정한 WebClient
- JPA, QueryDSL, Flyway, MariaDB
- Kafka 3 brokers + ZooKeeper 3 nodes
- Transactional Outbox, 멱등 소비자, 지수 백오프 재시도, DLT
- Redis cache + RedisInsight
- Springdoc OpenAPI/Swagger UI
- Actuator + Prometheus + Grafana + Loki + Grafana Alloy

애플리케이션 5개는 모두 로컬 JVM에서 실행합니다. Docker Compose는 MariaDB, Redis, Kafka/ZooKeeper와 관측 도구만 실행하며 애플리케이션 이미지나 컨테이너를 만들지 않습니다.

> ZooKeeper 기반 Kafka는 신규 운영 환경에서 권장되는 구성이 아닙니다. 이 저장소에서는 ZooKeeper 앙상블과 장애 상황을 학습하려는 요구에 따라 Confluent Platform 7.9 계열을 사용합니다. 이후 KRaft 마이그레이션 실험을 별도 단계로 진행할 수 있습니다.

## 서비스

| 서비스 | 책임 | 로컬 포트 | Swagger |
|---|---|---:|---|
| member-service | 회원 가입/조회 | 18081 | http://localhost:18081/swagger-ui.html |
| product-service | 상품 등록/조회, 재고 예약 | 18082 | http://localhost:18082/swagger-ui.html |
| cart-service | 장바구니 추가/조회 | 18083 | http://localhost:18083/swagger-ui.html |
| order-service | 주문 접수/상태 조회 | 18084 | http://localhost:18084/swagger-ui.html |
| notification-service | 이벤트 기반 알림 저장/조회 | 18085 | http://localhost:18085/swagger-ui.html |

각 서비스는 하나의 MariaDB 인스턴스를 공유하되 `member_service`, `product_service`, `cart_service`, `order_service`, `notification_service` 스키마로 격리합니다. 현재 로컬 실험용 DB 계정은 요청대로 모두 `root/root`입니다.

## 주문 이벤트 흐름

```mermaid
sequenceDiagram
    participant C as Client
    participant O as Order Service
    participant DB as Order DB/Outbox
    participant K as Kafka
    participant P as Product Service
    participant CA as Cart Service
    participant N as Notification Service

    C->>O: POST /api/v1/orders
    O->>DB: PENDING 주문 + order.placed Outbox
    DB-->>K: order.placed.v1
    K-->>P: 재고 예약 요청
    alt 재고 예약 성공
        P-->>K: inventory.reserved.v1
        K-->>O: 주문 CONFIRMED
        O-->>K: order.confirmed.v1
        K-->>CA: 장바구니 비우기
        K-->>N: 주문 확정 알림
    else 재고 부족
        P-->>K: inventory.rejected.v1
        K-->>O: 주문 REJECTED
        O-->>K: order.rejected.v1
        K-->>N: 주문 거절 알림
    end
```

이벤트 발행은 DB 변경과 같은 트랜잭션으로 서비스별 Outbox에 기록됩니다. 소비자는 자기 스키마의 `processed_event` 테이블을 소비자 측 멱등성 장부로 사용합니다. 동일한 `(event_id, consumer_name)`이 이미 있으면 Kafka 재전달 메시지의 비즈니스 처리를 건너뜁니다. 기술 오류는 서비스별 재시도 정책을 거쳐 `<원본 토픽>.DLT`로 이동하고, DLT listener가 자기 스키마의 `dead_letter_event`에도 적재합니다.

## 빠른 실행

### 1. Docker 인프라 실행

Compose에는 애플리케이션 서비스가 포함되어 있지 않습니다. 다음 명령은 DB, Redis, Kafka/ZooKeeper, Kafka UI, RedisInsight, Prometheus, Loki, Alloy, Grafana만 실행합니다.

```bash
docker compose up -d
```

### 2. 애플리케이션 로컬 실행

IDE에서 각 `*Application` 클래스를 실행하거나, 터미널에서 다음 스크립트로 로컬 JVM 5개를 한꺼번에 실행합니다.

```bash
./scripts/run-local-apps.sh
```

개별 실행이 필요하면 각 서비스별 `bootRun`을 사용합니다.

```bash
./gradlew :services:member-service:bootRun
./gradlew :services:product-service:bootRun
./gradlew :services:cart-service:bootRun
./gradlew :services:order-service:bootRun
./gradlew :services:notification-service:bootRun
```

기본 설정은 이미 Docker 인프라의 호스트 포트(`localhost:13309`, `16380`, `39092~39094`)를 바라봅니다. Gradle `bootRun`은 working directory를 레포 root로 고정하며, 실행 스크립트는 절대 로그 경로를 전달합니다. IDE에서는 working directory를 레포 root로 두거나 `LOG_DIR=<레포 절대경로>/logs` 환경변수를 지정합니다.

종료할 때 로컬 애플리케이션은 IDE에서 중지하거나 실행 스크립트에서 `Ctrl+C`를 누르고, 인프라는 다음과 같이 내립니다.

```bash
docker compose down
```

볼륨까지 삭제하는 `down -v`는 DB, Redis, RedisInsight, Grafana 데이터를 모두 지우므로 의도한 경우에만 사용합니다.

## 로컬 도구

| 도구 | URL/접속 정보 | 계정 |
|---|---|---|
| Kafka UI | http://localhost:19090 | 없음 |
| RedisInsight | http://localhost:15541 | Redis `redis:6379` 또는 host `localhost:16380` |
| Prometheus | http://localhost:19095 | 없음 |
| Grafana | http://localhost:13000 | `admin/admin` |
| Loki | http://localhost:13100/ready | 없음 |
| Grafana Alloy UI | http://localhost:12346 | 없음 |
| MariaDB | `localhost:13309` | `root/root` |
| Kafka external bootstrap | `localhost:39092,39093,39094` | 없음 |

첨부된 기존 Docker 환경에서 사용 중이던 `2181`, `3306~3308`, `5540`, `6379`, `9090~9091`, `29092~29095`는 사용하지 않습니다. 전체 포트표는 [프로젝트 명세](docs/PROJECT_SPEC.md)를 참고하세요.

## 로그 수집

각 Spring Boot 애플리케이션은 콘솔과 함께 `logs/<service>.log`에 로그를 기록합니다. Docker의 Grafana Alloy가 이 디렉터리를 읽어 Loki로 전송하며, Grafana의 `Spring Service Logs` 대시보드 또는 Explore에서 다음 LogQL로 조회할 수 있습니다.

```logql
{job="spring-services", application="order-service"}
```

`logs/.gitkeep`은 빈 로그 디렉터리를 Git에 남기기 위한 표시자일 뿐이며 실행 중에는 아무 동작도 하지 않습니다. 실제 로그 파일은 로컬 Spring 프로세스가 생성합니다.

## API 흐름 예시

```bash
# 1. 회원 가입
curl -X POST http://localhost:18081/api/v1/members \
  -H 'Content-Type: application/json' \
  -d '{"email":"dev@example.com","name":"개발자"}'

# 2. 상품 등록
curl -X POST http://localhost:18082/api/v1/products \
  -H 'Content-Type: application/json' \
  -d '{"name":"Kafka 실전","price":35000,"stock":100}'

# 3. 장바구니 추가
curl -X POST http://localhost:18083/api/v1/carts/items \
  -H 'Content-Type: application/json' \
  -d '{"memberId":1,"productId":1,"quantity":2}'

# 4. 주문 접수 (초기 응답은 PENDING)
curl -X POST http://localhost:18084/api/v1/orders \
  -H 'Content-Type: application/json' \
  -d '{"memberId":1}'

# 5. 비동기 처리 후 주문 상태 조회
curl http://localhost:18084/api/v1/orders/1

# 6. 알림 조회
curl http://localhost:18085/api/v1/notifications/members/1
```

## 문서

- [프로젝트 목표·아키텍처·포트·패키지 명세](docs/PROJECT_SPEC.md)
- [실험 시나리오](docs/EXPERIMENTS.md)
