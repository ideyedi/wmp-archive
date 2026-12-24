# 환경준비 

## SDKMAN 설치

> https://sdkman.io/install


## Gradle 설치

> sdk gradle install 4.9


## 코틀린 설치

> sdk kotlin install 1.2.60

## code convention

> code_style_guide.md 파일 참조

## save action

>* Preferences > Plugins > Save Actions 설치
>* Preferences > Other Settings > Save Actions > Formatting actions > optimize imports 체크
>* 리포맷은 개인 취향에 따르겠습니다.
>   * 저장할 때 무조건 실행, 특정 커맨드로 실행 옵션 있음
>   * 변경 부분만 리포맷, 파일 전체 리포맷 옵션 있음

# 실행 순서

1. review-docker 프로젝트 클론 (이미 받은 경우는 이 단계 스킵)
    * git clone ssh://user@example.com:7999/wonder/review-docker.git
2. review-docker 디렉토리에서 db 실행
    * docker-compose up
3. review-api 디렉토리에서 api 서버 실행
    * gradle bootRun -Dspring.profiles.active=local

# 소스 관련

## 구조

* java: 배송2.0 후기 패키지. 현재는 어드민, 파트너 등 내부 관리툴 api만 사용중
* kotlin: 리뷰2.0 패키지. 프론트 api들을 제공합니다.
    * api: 외부에 제공하는 api 패키지들
    * config: 각정 설정 파일들
        * security, restTemplate, jackson, db 등
    * common, core, lib: 공통으로 사용하는 클래스들
        * TODO: 역할 정리 및 패키지 변경 요망
    * dao: db 접근 패키지 
        * JPA entity, querydsl repository, JPA repository 등

## 트랜젝션

> 트랜젝션은 기본적으로 아래 annotation을 통해 슬레이브를 봅니다. (서비스 클래스 단위로 설정)

```
@Transactional(readOnly = true)
``` 

> 그 외에 CUD 작업이 필요한 메소드에는 아래와 같이 별도의 트랜젝션을 선언해주세요. (readOnly default = false)

```
@Transactional
```

> 트랜젝션은 서비스 레이어에서만 설정합니다.

# 문서화

> 현재 swagger 사용중. 사용법은 https://swagger.io/ 참조

아래는 각 접속 주소 (qa 이후 환경부터 id/pw 필요)

* local: http://localhost:8080/swagger-ui.html
* dev: http://internal.example.com/swagger-ui.html
* qa: http://internal.example.com/swagger-ui.html
* stg: http://internal.example.com/swagger-ui.html
* prod: http://internal.example.com/swagger-ui.html

유닛테스트에서 restdocs 를 고려한 경우, restdocs 문서를 생성할 수 있으며, 문서 생성 방법은 테스트 수행 후 
다음과 같이 gradle 명령을 실행해 주면 build/asciidoc 밑에 html 파일이 생성된다.

```
./gradlew :review-api:asciidoctor 
```