# ⚾ JURA ERP - 프랜차이즈 가맹점 발주 관리 시스템

> **본사(Admin)와 가맹점(Store) 간의 물류 흐름을 자동화한 웹 ERP 시스템입니다.** > 주문 승인부터 재고 차감, 배송 상태 추적, 취소 시 재고 복구까지 물류의 핵심 사이클을 구현했습니다.

<br>

## 🛠️ Tech Stack (기술 스택)

| 분류 | 기술 |
| --- | --- |
| **Frontend** | React, React Router, JavaScript (ES6+) |
| **Backend** | Java 17, Spring Boot 3.x, Spring Data JPA |
| **Database** | MySQL / H2 Database |
| **Collaboration** | Git, GitHub |

<br>

## 💡 Key Features (핵심 기능)

### 1. 📉 재고 무결성 보장 (Inventory Integrity)
- **자동 차감 로직:** 가맹점이 상품을 발주하면 서버에서 즉시 재고를 확인(`Check`)하고 차감(`Deduct`)합니다.
- **재고 방어:** 재고가 부족할 경우 주문을 원천 차단하여 데이터 불일치를 방지했습니다.
- **스마트 취소 시스템:** 관리자가 주문을 취소(`CANCELED`)할 경우, 차감되었던 재고가 자동으로 원복(`Restore`)되도록 `@Transactional`을 적용했습니다.

### 2. 🚛 주문 생애 주기 관리 (Order Lifecycle)
- **상태 머신:** 주문의 상태를 `APPROVED` → `SHIPPING` → `COMPLETED` 단계별로 관리합니다.
- **방어 로직:** 이미 배송이 시작된(`SHIPPING`) 건은 취소가 불가능하도록 비즈니스 로직을 구현하여 물류 사고를 예방했습니다.

### 3. 🏢 가맹점 자동화 및 권한 분리 (RBAC)
- **자동 매장 생성:** 가맹점 승인 시, `User` 테이블과 연동된 `Store` 데이터를 자동으로 생성하여 초기 세팅 과정을 자동화했습니다.
- **데이터 격리:** 점주 로그인 시 본인의 가맹점(`StoreId`) 데이터만 조회되도록 JPA Repository를 커스텀했습니다.

<br>

## 📸 ScreenShots (구현 화면)

| 관리자 - 실시간 주문 관리 | 점주 - 내 주문 내역 및 상태 |
| :---: | :---: |
| *(여기에 관리자 페이지 스크린샷을 넣으세요)* | *(여기에 점주 페이지 스크린샷을 넣으세요)* |
| 주문 상태 변경 및 취소 처리 | 실시간 배송 상태 확인 |

<br>

## 🔥 Trouble Shooting (문제 해결 경험)

### Issue: 승인 완료된 유저의 매장 정보 누락 (NullPointerException)
- **문제 상황:** 회원가입 승인(`Approved=true`)은 되었으나, 실제 `Store` 테이블에 데이터가 생성되지 않아 발주 시 에러 발생.
- **원인 분석:** 승인 로직에 단순 상태 변경 코드만 존재하고, 매장 생성 로직이 누락됨을 확인.
- **해결:** `OrderController`의 승인 메서드에 **매장 자동 생성 로직**을 추가하고, 트랜잭션(`@Transactional`)으로 묶어 유저 승인과 매장 생성이 동시에 이루어지도록 수정하여 해결함.

### Issue: 주문 취소 시 재고 데이터 불일치
- **문제 상황:** 주문을 취소했음에도 상품 재고가 돌아오지 않는 현상 발견.
- **해결:** 주문 취소 API 호출 시, 해당 주문의 수량(`Quantity`)만큼 상품 재고(`Stock`)를 `+` 연산하여 업데이트하는 로직을 추가하여 데이터 무결성을 확보함.

<br>

## 🚀 How to Run (실행 방법)

1. **Backend**
   ```bash
   cd server
   ./gradlew bootRun