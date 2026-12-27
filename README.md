# AI Commerce

패션 상품의 탐색부터 결제·출고까지 처리하는 Spring Boot 백엔드입니다. 구매·찜 이력으로 상품을 추천하고, 구매자가 남긴 리뷰를 색인해 사이즈 상담에 활용합니다.

[결제와 재고](#결제와-재고) · [개인화 상품 추천](#개인화-상품-추천) · [리뷰 기반 사이즈 상담](#리뷰-기반-사이즈-상담) · [시스템 구성](#시스템-구성) · [주요 API](#주요-api) · [향후 계획](#향후-계획)

## 주요 기능

### 결제와 재고

토스페이먼츠(PG)의 결제 승인과 내부 주문 저장은 서로 다른 시스템에서 이루어집니다. **결제는 승인됐지만 주문을 완료하지 못한 경우**, 실제 승인 내역을 확인한 뒤 결제를 취소합니다.

| 등록 카드 간편결제 | 위젯 결제 | 결제 완료 |
|:---:|:---:|:---:|
| ![등록 카드 선택 및 결제 요청](docs/readme/payment-card.png) | ![토스페이먼츠 결제 위젯](docs/readme/payment-widget.png) | ![등록 카드 결제 완료](docs/readme/payment-complete.png) |

**결제 준비와 승인, 장애 복구 흐름**

승인과 보상 단계는 등록 카드 결제를 기준으로 표시했습니다.

[![주문 준비부터 PG 승인 및 보상 처리까지](docs/readme/payment-flow.png)](docs/readme/payment-flow.png)

#### 등록 카드 결제 흐름

1. **주문 준비** — 주문번호별로 Redis 분산락을 획득하고 주문자, 결제 수단, 금액을 확인합니다. 신규 주문은 재고를 예약하고, 이미 승인된 주문은 기존 결제 결과를 반환합니다.
2. **승인 요청** — 승인 시도를 기록한 뒤 DB 트랜잭션을 종료하고 락을 해제합니다. 이후 토스페이먼츠에 승인을 요청해 응답을 기다리는 동안 DB 커넥션을 점유하지 않습니다.
3. **결제 확정** — 주문 락을 다시 획득하고 주문번호·금액·결제키를 검증합니다. 주문과 결제를 완료 상태로 변경하고 승인 원장과 출고 요청을 저장한 뒤 완료 화면을 표시합니다.

#### 결제 중 발생할 수 있는 장애

| 상황 | 처리 방식 |
|---|---|
| PG가 승인을 명시적으로 거절 | 거절 사유를 기록하고 예약 재고를 해제합니다. |
| 승인 요청 전송 후 타임아웃 또는 응답 해석 실패 | 승인 여부가 불확실하므로 예약 재고를 유지하고 보상 작업을 등록합니다. |
| PG 승인 후 내부 DB 반영 실패 | 결제 완료 응답을 보내지 않고 별도 트랜잭션으로 보상 작업 저장을 시도합니다. |
| 서버 종료 또는 보상 작업 저장 실패 | 복구 작업이 결과 미확정(`UNKNOWN`) 또는 장시간 처리 중(`PROCESSING`)인 거래를 찾아 PG 상태를 재조회합니다. |
| 주문번호·금액·결제키 불일치 | 다른 거래를 취소하지 않도록 자동 처리를 중단하고 관리자 검토 대상으로 분류합니다. |

#### 비동기 보상 트랜잭션

1. **보상 대상 등록** — 같은 승인 시도에 대한 보상 작업이 있으면 재사용합니다. 저장이 완료되면 비동기 작업이 주문번호로 PG 거래를 조회합니다.
2. **승인 여부 확인** — PG에서 승인이 확인되면 주문과 금액을 다시 검증합니다. 주문 완료나 신규 출고 없이 취소 작업을 생성하고, 동일한 취소 요청을 식별할 멱등성 키를 저장합니다.
3. **취소 및 재고 처리** — PG에 전액 취소를 요청합니다. 이미 전액 취소된 거래는 취소를 다시 요청하지 않고 결과만 반영합니다. 미승인이 확정되면 예약 재고를 해제하고 종료합니다.
4. **미확정 거래 재처리** — 조회 장애 등으로 결과를 확정할 수 없으면 재고를 유지하고 스케줄러가 다시 확인합니다.

**거래 대사** — PG 거래 내역과 내부 원장을 양방향으로 대조해 승인·취소 누락과 금액·거래 식별자 불일치를 기록합니다.

[결제 승인](src/main/java/com/sh/aicommerce/payment/service/PaymentService.java) · [결제 복구](src/main/java/com/sh/aicommerce/payment/service/PaymentRecoveryService.java) · [보상 처리](src/main/java/com/sh/aicommerce/paymentCompensation/service/PaymentCompensationService.java) · [취소 재고 반영](src/main/java/com/sh/aicommerce/orderCancellation/service/OrderCancellationInventoryService.java) · [결제 로그 규약](docs/payment-logging.md)

### 개인화 상품 추천

최근 7일간 구매하거나 찜한 상품을 바탕으로 취향이 비슷한 회원을 묶고, 각 군집에서 많은 회원이 구매한 상품을 추천합니다. 비로그인 사용자나 추천 후보가 없는 회원에게는 인기 상품 10개를 보여줍니다.

| 회원별 추천 | 전체 인기 상품 |
|:---:|:---:|
| ![회원의 군집에서 추천한 후드 상품](docs/readme/recommendations.png) | ![전체 구매 이력으로 집계한 인기 상품](docs/readme/popular.png) |

[![회원 관심사 벡터 생성, 군집 평가와 학습, 회원 재배정 및 추천 조회](docs/readme/recommendation-flow.png)](docs/readme/recommendation-flow.png)

#### 추천이 만들어지는 과정

1. **회원 관심사 계산** — 구매와 찜에 서로 다른 가중치를 부여하고, 오래된 행동의 영향은 줄입니다. 이 점수를 상품 임베딩에 곱해 합산한 뒤 정규화해 회원별 관심사 벡터를 만듭니다.
2. **군집 수 선택과 학습** — 군집 수(K)와 초기 중심점을 바꿔 가며 Spherical K-Means를 반복 실행합니다. 관리자가 평가 지표와 구매 분포를 비교해 K를 선택하면 해당 설정으로 모델을 학습합니다.
3. **회원 재배정과 추천 공개** — 최신 관심사 벡터와 코사인 유사도가 가장 높은 군집에 회원을 배정합니다. 군집별 고유 구매자 수로 상품 순위를 매기고, 후보 수와 배치 버전을 검증한 뒤 추천 목록을 공개합니다.
4. **추천 조회** — 공개 배치 ID와 군집 ID로 Redis를 조회합니다. 캐시에 없으면 DB에서 후보를 읽어 캐시를 채웁니다.

#### 군집 수에 따른 구매 분포 비교

| K별 손실과 군집 품질 | K = 8과 K = 11의 카테고리별 구매 분포 |
|:---:|:---:|
| [![손실 곡선과 실루엣 점수 및 ARI 비교](docs/readme/cluster-evaluation.png)](docs/readme/cluster-evaluation.png) | [![두 군집 수에서 상품 소분류별 구매 회원 비율을 비교한 히트맵](docs/readme/cluster-category-distribution.png)](docs/readme/cluster-category-distribution.png) |

이 평가에서는 손실 감소가 완만해지는 지점과 최고 실루엣 점수가 **K = 8**에서 일치했고, 반복 학습 간 군집 배정의 일관성(ARI)은 **K = 11**에서 가장 높았습니다. 오른쪽 표는 각 군집에서 해당 카테고리를 구매한 회원의 비율이 높을수록 파란색이 진해집니다.

[회원 벡터 계산](src/main/java/com/sh/aicommerce/batch/memberClustering/service/MemberProductVectorBuilder.java) · [군집 모델](src/main/java/com/sh/aicommerce/batch/memberClustering/model/MemberClusterModel.java) · [배치 공개 검증](src/main/java/com/sh/aicommerce/batch/memberClustering/tasklet/PublishClusterRecommendationTasklet.java) · [추천 조회](src/main/java/com/sh/aicommerce/recommendation/service/RecommendationService.java)

#### 추천 실험

**축구화를 구매하던 회원이 셔츠 2종과 후드 3종을 더 구매하면 추천 목록이 어떻게 바뀔까요?**

같은 군집 모델을 유지한 채 회원 배정과 추천 후보를 다시 생성했습니다. 실험 회원의 추천 상위 10개는 축구화 10개에서 후드 10개로 바뀌었습니다.

| 비교 항목 | 추가 구매 전 | 추가 구매 후 |
|---|---:|---:|
| 군집 모델 ID | 21 | 21 |
| 회원이 속한 군집 | 5번 | 6번 |
| 공개된 추천 배치 ID | 119 | 121 |
| 군집의 추천 후보 | 16종 | 25종 |
| 상위 10개 중 이미 구매한 상품 | 2개 | 3개 |

[실험 조건, 구매 내역, 추천 순위 및 검증 SQL](clustering/AppropriateCluster/AppropriateClusterResult.md)

### 리뷰 기반 사이즈 상담

사용자가 상품을 선택하면 [상담 Agent](https://github.com/dhgudehd98/chatbot-agent)가 체형과 선호하는 핏에 맞는 구매 리뷰를 찾아 사이즈를 제안합니다. 아래 대화에서는 같은 상품을 **오버핏으로 입을 때 XL**, **정핏으로 입을 때 L**을 추천한 뒤, 다른 상품으로 상담을 이어갑니다.

| ① 상품 재검색과 선택 | ② 오버핏에서 정핏으로 변경 | ③ 다른 상품으로 전환 |
|:---:|:---:|:---:|
| ![롱슬리브로 다시 검색한 뒤 4번 상품 선택](docs/readme/product-search.png) | ![177cm 80kg 사용자가 핏을 바꿔 질문한 결과](docs/readme/fit-change.png) | ![다른 저지를 선택하고 오버핏 사이즈 문의](docs/readme/product-change.png) |

**리뷰 색인과 상담 흐름**

[![리뷰 비동기 색인, 미처리 메시지 복구 및 상담 도구 실행](docs/readme/review-agent-flow.png)](docs/readme/review-agent-flow.png)

1. **리뷰 색인** — 리뷰 변경과 Outbox 이벤트를 같은 트랜잭션에 저장합니다. Redis Streams 소비자가 등록·수정된 리뷰의 임베딩을 만들고, 원본의 최신 상태를 확인한 뒤 Elasticsearch에 반영합니다. 삭제된 리뷰는 색인에서 제거합니다.
2. **상품 선택** — Agent가 질문과 대화 이력을 보고 상품 검색·후보 선택·리뷰 조회 도구를 선택합니다. 후보가 여러 개면 사용자에게 선택을 요청합니다.
3. **리뷰 검색과 답변** — 선택한 상품에서 키와 몸무게는 범위 필터로, 핏과 착용감은 벡터 유사도 검색으로 비교합니다. 검색된 구매 리뷰를 근거로 사이즈별 착용감을 설명합니다.
4. **후속 상담** — “그럼 정핏은?”처럼 핏만 바꾸면 선택한 상품을 유지합니다. 다른 상품을 요청하면 새 후보를 검색해 상담 대상을 전환합니다.

[리뷰 저장](src/main/java/com/sh/aicommerce/review/service/ReviewService.java) · [비동기 색인](src/main/java/com/sh/aicommerce/outboxEvent/redis/ReviewOutboxIndexConsumer.java) · [미처리 메시지 복구](src/main/java/com/sh/aicommerce/outboxEvent/redis/ReviewOutboxPendingService.java)

## 시스템 구성

[![고객과 관리자 요청, 결제, 추천 배치 및 리뷰 색인 구성](docs/readme/architecture.svg)](docs/readme/architecture.svg)

| 영역 | 기술과 역할 |
|---|---|
| 애플리케이션 | Java 17, Spring Boot 3.2.5, Spring MVC, Spring Security, Thymeleaf |
| 데이터 | MySQL, Spring Data JPA, QueryDSL |
| 검색·이벤트 | Elasticsearch, Nori 한국어 분석기, Redis, Redis Streams |
| 추천·배치 | Spring AI, OpenAI Embeddings, ELKI Spherical K-Means, Spring Batch |
| 결제·검증 | 토스페이먼츠, JUnit 5, Mockito, MockMvc |

## 주요 API

| 메서드 | 경로 | 기능 |
|---|---|---|
| GET | `/api/search?keyword=후드` | 상품 검색 |
| GET | `/api/search/autoCompletion` | 브랜드 자동완성 |
| GET | `/api/recommend` | 회원 군집 추천 또는 인기 상품 |
| GET | `/api/order/list` | 회원 주문 내역 |
| POST | `/api/review/{orderItemId}` | 구매 상품 리뷰 작성 |
| GET | `/api/admin/payment/list` | 관리자 결제 내역 |
| GET | `/api/admin/orders/{orderId}/timeline` | 주문별 처리 이력 |
| GET | `/api/admin/clusters/evaluations` | 군집 평가 이력 |

회원 API는 `Authorization: Bearer <accessToken>`으로 회원을 식별합니다. 관리자 API는 별도의 HTTP 세션을 사용합니다.

## 향후 계획

- **AI 결제 이상 거래 탐지** — 승인·취소 이력에서 평소와 다른 거래 패턴을 찾아 관리자에게 알립니다.
- **AI 관리자 운영 분석 Agent** — 관리자가 자연어로 질문하면 주문·결제·재고 지표를 조회하고 주요 변화를 요약합니다.
- **AI 재고 수요 예측 및 자동 발주 추천** — 상품 옵션별 판매 추이와 창고별 재고를 바탕으로 수요를 예측하고 발주 시점과 수량을 추천합니다.
