# 실험 시나리오

## 1. Outbox 원자성

1. 회원 또는 주문 API를 호출한다.
2. Kafka broker를 모두 중지한다.
3. 호출한 서비스의 스키마에서 DB 변경과 `outbox_event=PENDING`이 함께 커밋됐는지 확인한다.
4. Kafka를 복구한 뒤 Outbox가 `PUBLISHED`로 바뀌고 이벤트가 도착하는지 확인한다.

관찰 지표: `outbox_published_total`, `outbox_failed_total`, Outbox pending row 수.

## 2. 멱등 소비

Kafka UI에서 동일한 envelope와 `eventId`를 같은 토픽에 여러 번 발행한다. 재고, 주문 상태, 알림이 한 번만 반영되고 `processed_event`가 유니크 키로 중복을 막는지 확인한다.

## 3. DLT

역직렬화가 불가능한 payload 또는 존재하지 않는 주문 ID를 포함한 이벤트를 발행한다. 지수 백오프 재시도 후 `<topic>.DLT`에서 원본 record와 예외 header를 확인하고, 해당 consumer 서비스 스키마의 `dead_letter_event`에 같은 topic/partition/offset이 한 번만 적재됐는지 확인한다.

## 4. 동시 재고 예약

재고보다 많은 동시 주문을 발생시킨다. 상품 서비스가 product id 순서대로 비관적 row lock을 잡으며, 성공한 주문만 재고를 차감하고 나머지는 `REJECTED`가 되는지 확인한다.

## 5. Broker 장애

replication factor 3, `min.insync.replicas=2`, `acks=all` 상태에서 broker 한 대를 중지한다. 이벤트 발행이 계속되는지, leader election 중 latency 변화가 어떻게 나타나는지 확인한다. 두 대를 중지하면 발행이 실패하고 Outbox가 재시도하는지 확인한다.

## 6. ZooKeeper 장애

ZooKeeper 한 대, 두 대를 순차적으로 중지해 quorum 유무에 따른 cluster 동작 차이를 확인한다. 이 실험은 ZooKeeper 방식의 운영 특성을 이해하기 위한 것이며 신규 시스템에서는 KRaft와 비교한다.

## 7. 캐시

상품 조회를 반복 호출해 Redis hit/miss와 DB query 감소를 확인한다. 재고 예약 이벤트 처리 뒤 상품 캐시가 evict되어 변경된 재고가 조회되는지 확인한다.

## 8. Loki 로그 상관관계

로컬 애플리케이션 5개를 실행하고 주문을 생성한다. Grafana의 `Spring Service Logs` 대시보드에서 `order-service`, `product-service`, `cart-service`, `notification-service`를 차례로 선택해 이벤트 흐름을 확인한다.

Alloy UI에서 파일 target 상태를 확인하고 Loki의 `{job="spring-services"}` 쿼리 결과가 각 `logs/<service>.log` 파일과 일치하는지 비교한다. 서비스가 중단됐다 재시작된 뒤에도 Alloy의 position 정보로 중복 수집이 제한되는지 확인한다.
