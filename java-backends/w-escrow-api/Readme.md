# escrow-api
주문업무 API입니다.

---
## History
- 2019.07.04 readme 생성
-
---
## Environment
#### Version
- GreenFramework : 1.0.3-RELEASE
- SrpingBoot : 1.5.19
- Java : 1.8
- 
---
## Dev Settings
#### IntelliJ Plugin 
```
- lombok
```

#### IntelliJ Lombok 빌드 설정
- Intellij Idea -> Preferences -> Compiler -> Annotation Processors -> Enable annotation processing


#### WAS Config (tomcat server)
##### Local Port 
- 8080

##### Hosts
- 10.102.xxx.xxx internal.example.com

##### VM Options
- -Dspring.profiles.active=local


## springdoc-openapi 적용

### 왜 적용했나
버전 별로 다른 api문서를 볼 수 있도록 하기 위해

https://springdoc.org/faq.html#how-can-i-define-multiple-openapi-definitions-in-one-spring-boot-project

### V1 API
http://internal.example.com:8080/swagger-ui/index.html?url=/v3/api-docs/V1-API#/

### V2 API
http://internal.example.com:8080/swagger-ui/index.html?url=/v3/api-docs/V2-API#/

##### 참고사이트

https://github.com/springdoc/springdoc-openapi

https://springdoc.org/

마이그레이션 : https://springdoc.org/migrating-from-springfox.html
  
데이터 모델 : https://swagger.io/docs/specification/data-models/