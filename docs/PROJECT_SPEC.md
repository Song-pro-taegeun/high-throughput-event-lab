# 프로젝트 명세

## 1. 목표

`high-throughput-event-lab`은 주문 도메인을 기반으로 다음 내용을 코드와 장애 실험으로 확인하기 위한 저장소다.

1. 단일 저장소 안에서 독립 실행 가능한 Spring Boot 서비스를 관리한다.
2. 서비스 간 데이터베이스를 스키마 단위로 격리하고 다른 서비스의 테이블을 직접 조회하지 않는다.
3. 상태 변경은 Kafka 이벤트를 중심으로 전파하고, 즉시 응답이 필요한 조회만 WebClient로 호출한다.
4. DB 트랜잭션과 이벤트 발행의 원자성 문제를 Transactional Outbox로 다룬다.
5. at-least-once 전달에서 발생하는 중복을 소비자 멱등성 테이블로 제어한다.
6. 재시도 불가능한 메시지를 DLT로 격리하고 운영자가 Kafka UI에서 확인할 수 있게 한다.
7. HTTP, JVM, Kafka client, Outbox 지표를 Prometheus/Grafana에서 관찰한다.
8. 로컬 JVM 로그를 Alloy로 수집해 Loki/Grafana에서 서비스별로 검색한다.

## 2. 기술 스택

| 영역 | 기술 |
|---|---|
| Language/Runtime | Java 17 |
| Application | Spring Boot 3.5.16 |
| API | Spring MVC, Springdoc OpenAPI 2.10.1 |
| Synchronous client | Spring WebFlux WebClient |
| Persistence | Spring Data JPA, QueryDSL 5.1, Flyway, MariaDB 10.11 |
| Messaging | Spring Kafka, Kafka 3 brokers, ZooKeeper 3 nodes |
| Cache | Redis 7.4 |
| Observability | Actuator, Micrometer, Prometheus, Grafana, Loki, Grafana Alloy |
| Local orchestration | 애플리케이션은 로컬 JVM, 인프라만 Docker Compose |

## 3. 모듈 구조

```text
high-throughput-event-lab
├── common
│   ├── event-contracts     # 토픽명, 이벤트 envelope/payload
│   └── web-support         # 공통 오류 응답/예외 처리
├── services
│   ├── member-service       # Kafka producer/topic + Outbox
│   ├── product-service      # Kafka producer/consumer + Outbox/DLT/멱등성 + Redis
│   ├── cart-service         # Kafka producer/consumer + Outbox/DLT/멱등성 + Redis
│   ├── order-service        # Kafka producer/consumer + Outbox/DLT/멱등성
│   └── notification-service # Kafka consumer + DLT/멱등성
├── docker                  # DB init, Prometheus/Loki/Alloy/Grafana provisioning
├── docs
├── logs                    # 로컬 Spring 로그, Alloy 수집 대상
├── scripts                 # 로컬 애플리케이션 실행 도구
├── compose.yaml
└── settings.gradle
```

서비스 내부 패키지는 역할이 드러나도록 다음 원칙을 사용한다.

```text
com.eventscale.<service>
├── application    # use case와 Kafka listener
├── config         # Kafka/topic/retry, Redis, QueryDSL, WebClient 설정
├── controller     # HTTP adapter
├── dlt            # 해당 서비스 DLT를 DB에 적재하는 listener
├── domain         # enum/value object/domain policy
├── dto            # HTTP request/response
├── entity         # JPA entity
├── idempotency    # 해당 consumer의 processed_event 접근
├── outbox         # 해당 producer의 적재/폴링/발행 scheduler
├── repository     # JPA/QueryDSL repository
└── service        # 외부 서비스 client 등 보조 service
```

모든 서비스에 빈 패키지를 강제로 만들지는 않으며 해당 책임이 있을 때만 생성한다.

`common`에는 프로세스 독립적인 이벤트 계약과 HTTP 오류 계약만 둔다. Kafka listener/container 설정, topic 선언, Outbox scheduler, DLT listener, 멱등성 저장소, Redis CacheManager 같은 실행 컴포넌트는 이를 실제로 사용하는 애플리케이션 내부에 둔다. 각 애플리케이션의 component scan 범위도 자신의 패키지와 `common.web`으로 제한해 다른 서비스의 런타임 Bean이 섞이지 않게 한다.

의존성 주입 대상 Spring Bean은 의존성을 `final` 필드로 선언하고 Lombok `@RequiredArgsConstructor`로 생성자 주입한다. 설정값으로 WebClient 자체를 조립하는 등 생성 시 별도 로직이 필요한 경우에만 명시적 생성자를 사용하며 필드 주입은 사용하지 않는다.

## 4. 서비스와 데이터 소유권

| 서비스 | 스키마 | 주요 테이블 | 책임 |
|---|---|---|---|
| member-service | `member_service` | `members`, `outbox_event` | 회원 가입/조회, 이벤트 발행 |
| product-service | `product_service` | `products`, `outbox_event`, `processed_event`, `dead_letter_event` | 상품/가격/재고 소유, 주문 이벤트 소비 |
| cart-service | `cart_service` | `carts`, `cart_items`, `outbox_event`, `processed_event`, `dead_letter_event` | 회원별 장바구니, 주문 확정 소비 |
| order-service | `order_service` | `orders`, `order_lines`, `outbox_event`, `processed_event`, `dead_letter_event` | 주문 상태 머신, 재고 결과 소비 |
| notification-service | `notification_service` | `notifications`, `processed_event`, `dead_letter_event` | 회원/주문 이벤트 기반 알림 projection |

스키마는 하나의 MariaDB 컨테이너에 있지만 논리적으로 분리되어 있다. 서비스 코드와 계정까지 완전히 분리하는 단계는 후속 실험 범위로 둔다. 현재는 로컬 학습 요구에 따라 모든 스키마가 `root/root`를 사용한다.

테이블 역시 서비스 스키마에 귀속된다. 이벤트를 발행하는 서비스만 `outbox_event`를 갖고, 이벤트를 소비하는 서비스만 `processed_event`와 `dead_letter_event`를 갖는다. 따라서 발행만 하는 member-service에는 멱등성/DLT 테이블이 없고, 소비만 하는 notification-service에는 Outbox가 없다.

## 5. 통신 원칙

### Kafka

- 회원 가입, 상품 등록, 장바구니 변경, 주문/재고 상태 변경을 비동기로 전파한다.
- 메시지 key는 aggregate id를 사용해 같은 aggregate의 순서를 같은 partition 안에서 유지한다.
- 원본 토픽은 6 partitions, replication factor 3, `min.insync.replicas=2`다.
- producer는 `acks=all`, idempotence를 활성화한다.
- producer 서비스가 자신이 발행하는 원본 topic을 선언하고, consumer 서비스가 자신의 consumer group과 `<topic>.DLT`를 선언한다.
- consumer 처리 실패 시 서비스 내부 `DefaultErrorHandler`가 지수 백오프 후 `<topic>.DLT`로 보낸다.
- 서비스 내부 DLT listener가 원본 payload, 예외 header, topic/partition/offset을 자기 스키마의 `dead_letter_event`에 멱등 적재한다.

Kafka broker cluster 자체는 공용 인프라지만 topic 선언, consumer group, retry/DLT 정책과 저장 테이블의 소유권은 서비스별로 분리한다.

### WebClient

- 장바구니 추가 시 상품의 현재 이름·가격·재고 snapshot을 조회한다.
- 주문 접수 시 회원 존재 여부와 장바구니 snapshot을 조회한다.
- 외부 HTTP 호출 중에는 DB 트랜잭션을 열지 않는다.
- 현재 timeout은 connect 1초, response 2초, 전체 block 3초다.

## 6. 정합성 모델

### Transactional Outbox

도메인 변경과 `outbox_event` insert를 같은 로컬 DB 트랜잭션으로 커밋한다. 폴러는 Spring Data JPA의 `PESSIMISTIC_WRITE`와 skip-locked lock hint를 사용해 `FOR UPDATE SKIP LOCKED`로 이벤트를 선점하고, 짧은 트랜잭션 안에서 `PROCESSING` 및 lease/token을 기록한다. Kafka 전송은 DB lock을 해제한 뒤 수행하며, 성공한 worker만 claim token 조건으로 `PUBLISHED` 상태를 갱신한다.

Kafka 전송 성공과 Outbox 상태 변경 사이에 프로세스가 종료되면 같은 이벤트가 재발행될 수 있다. 이는 의도된 at-least-once 모델이며 소비자의 `processed_event(event_id, consumer_name)` 유니크 키가 중복 처리를 막는다.

Outbox 폴러는 member/product/cart/order 애플리케이션 안의 `@Scheduled` 컴포넌트로 실행된다. 공용 scheduler는 없으며 각 서비스가 자신의 스키마에 있는 `outbox_event`만 읽는다. DLT DB 적재 역시 `(dlt_topic, partition_id, offset_value)` 유니크 키로 재수신을 안전하게 처리한다.

### Processed Event

`processed_event`는 Kafka offset 저장소나 도메인 이벤트 이력 테이블이 아니라, 소비자 측의 멱등성 장부(inbox)다. Kafka listener는 비즈니스 로직을 실행하기 전에 `(event_id, consumer_name)`을 원자적으로 insert한다. insert 성공 시에만 처리를 계속하고, 이미 같은 키가 있으면 재전달된 메시지로 보고 즉시 종료한다.

이 insert는 비즈니스 상태 변경 및 후속 Outbox insert와 같은 로컬 DB 트랜잭션에 참여한다. 처리 중 예외가 발생하면 멱등성 기록도 함께 rollback되므로 Kafka 재시도에서 다시 처리할 수 있다. 반대로 DB commit 후 Kafka offset commit 전에 장애가 나면 메시지가 다시 전달되더라도 이미 커밋된 `processed_event`가 중복 재고 차감·상태 전이·알림 생성을 차단한다.

키에 `consumer_name`을 포함한 이유는 하나의 이벤트를 여러 논리 consumer가 각자 한 번씩 처리할 수 있어야 하기 때문이다. `event_id`만 유니크하면 첫 consumer가 기록한 이벤트를 다른 정상 consumer까지 중복으로 오판하게 된다.

첫 처리 전에는 잠글 행 자체가 없으므로 `exists` 조회 후 `save`하거나 비관적 락을 거는 방식은 동시 요청 사이에 경쟁 조건이 남는다. 따라서 `ProcessedEventRepository`는 Spring Data JPA repository의 원자적 `INSERT IGNORE` native query를 사용한다. DLT audit도 같은 이유로 Kafka의 `(dlt_topic, partition_id, offset_value)` 유니크 키를 원자적으로 insert한다. 두 경우 모두 `JdbcTemplate`은 사용하지 않는다.

### Redis

Redis 서버는 로컬 실험 편의를 위해 하나를 공유하지만 CacheManager는 product/cart 서비스가 각각 소유한다. product는 logical DB 0, `product-service::` prefix와 10분 TTL을 사용하고, cart는 logical DB 1, `cart-service::` prefix와 5분 TTL을 사용해 key namespace와 정책을 독립적으로 관리한다. `REDIS_DATABASE` 환경변수로 각 값을 재정의할 수 있다.

### 주문 choreography

1. 주문 서비스가 `PENDING` 주문과 `order.placed.v1` 이벤트를 기록한다.
2. 상품 서비스가 상품 ID 순서대로 row lock을 획득해 deadlock 가능성을 줄인다.
3. 모든 상품의 재고를 먼저 검증한 뒤 한 트랜잭션에서 차감한다.
4. 성공 시 `inventory.reserved.v1`, 비즈니스 실패 시 `inventory.rejected.v1`을 발행한다.
5. 주문 서비스는 각각 `CONFIRMED` 또는 `REJECTED`로 전이한다.
6. 확정 이벤트를 받은 장바구니 서비스가 장바구니를 비우고 알림 서비스가 결과를 projection한다.

## 7. 실행 모델과 포트 계획

Spring Boot 애플리케이션 5개는 IDE 또는 Gradle/로컬 JVM 프로세스로 실행한다. Compose에는 애플리케이션 서비스 정의가 없으며 인프라와 관측 도구만 포함한다. 모든 datasource, Redis, Kafka, WebClient 기본 주소는 컨테이너 hostname이 아니라 `localhost`의 host port를 사용한다. Prometheus는 Docker Desktop의 `host.docker.internal`을 통해 로컬 애플리케이션의 Actuator endpoint를 수집한다.

첨부된 다른 프로젝트의 포트와 겹치지 않도록 별도 대역을 사용한다.

| 구성 요소 | Host port | Container port/실행 위치 |
|---|---:|---:|
| member-service | 18081 | 로컬 JVM |
| product-service | 18082 | 로컬 JVM |
| cart-service | 18083 | 로컬 JVM |
| order-service | 18084 | 로컬 JVM |
| notification-service | 18085 | 로컬 JVM |
| MariaDB | 13309 | 3306 |
| Redis | 16380 | 6379 |
| RedisInsight | 15541 | 5540 |
| ZooKeeper 1/2/3 | 12181/12182/12183 | 2181 |
| Kafka broker 1/2/3 | 39092/39093/39094 | 9093 |
| Kafka UI | 19090 | 8080 |
| Prometheus | 19095 | 9090 |
| Grafana | 13000 | 3000 |
| Loki | 13100 | 3100 |
| Grafana Alloy UI | 12346 | 12345 |

## 8. 모니터링

각 서비스는 `/actuator/prometheus`를 노출하고 레포 기준 `logs/<service>.log`에 파일 로그를 기록한다. `bootRun`은 working directory를 레포 root로 고정하고, `scripts/run-local-apps.sh`는 `LOG_DIR`을 레포의 절대 경로로 전달한다. IDE 실행 시에도 working directory를 레포 root로 두거나 `LOG_DIR=<레포 절대경로>/logs`를 지정한다. Docker의 Alloy는 host의 `./logs`를 `/var/log/apps`로 read-only mount해 Loki로 보낸다.

Grafana에는 Prometheus와 Loki datasource 및 다음 대시보드가 provisioning된다.

- 서비스별 HTTP RPS
- HTTP p95 latency
- HTTP 5xx rate
- 토픽별 Outbox 발행량
- 서비스별 JVM heap 사용량
- 서비스별 로그 발생량
- 서비스 선택형 실시간 로그 조회

Kafka topic/partition/consumer 상태와 DLT 메시지는 Kafka UI에서 확인한다. Redis key와 TTL은 RedisInsight에서 확인한다.

## 9. 의도적으로 남겨 둔 확장 지점

- ZooKeeper cluster를 KRaft controller quorum으로 마이그레이션
- 서비스별 DB 계정과 물리 DB 분리
- API Gateway와 service discovery
- 주문 saga timeout/보상 트랜잭션
- Outbox polling을 Debezium CDC로 비교
- Kafka broker/consumer lag exporter와 알림 규칙 추가
- Testcontainers 기반 통합 테스트
- k6/Gatling 부하 테스트와 성능 보고서 자동화
