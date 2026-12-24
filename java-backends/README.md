# java-backends

WeMakePrice Spring · Gradle 멀티모듈 백엔드 API 모음입니다.

| 프로젝트 | 모듈 구조 | 핵심 설정 파일 | 정제 내역 |
| :--- | :--- | :--- | :--- |
| [`w-review-api/`](w-review-api/) | `review-api`, `review-dto` | `review-api/src/main/resources/application.yml`, `review-dto/build.gradle` | DB/API 시크릿, Maven Nexus 자격증명, 내부 URL/IP 마스킹, 테스트 영상(`aos_sample.mp4`) 제외 |
| [`w-escrow-api/`](w-escrow-api/) | `escrow-api`, `escrow-dto`, `escrow-support`, `order-api-adaptor` | `escrow-api/src/main/resources/application-datasource.yml`, `application-mq.yml` | DB/MQ 비밀번호, 내부 URL/IP/이메일 마스킹 |
