# 로컬 개발환경 설정

## rabbitMq docker 사용

로컬환경에서 rabbitmq를 테스트 하기 위해서 docker를 사용합니다.

### 실행 방법

먼저 [Docker](https://www.docker.com/)를 설치합니다.

도커 설치 후 실행 권한을 줍니다.

```bash
$ chmod 755 ./rabbitmq/start.sh
$ chmod 755 ./rabbitmq/stop.sh
```

시작은 아래와 같습니다.

```bash
$ ./rabbitmq/start.sh
```

[http://localhost:15672/](http://localhost:15672/) 로 접속하시면 됩니다.

id/pwd는 order/order 이고 권한도 이미 설정되어 있습니다.

application.yml의 local에 있는 설정과 동일하게 했습니다.

종료는 아래와 같습니다.

 ```bash
 $ ./rabbitmq/stop.sh
 ```

### tomcat을 local 프로파일로 실행시

application-mq.yml파일에 profiles: local 하위의 enabled: false -> true로 바꿔준 뒤 tomcat을 실행하세요.

### 메세지 크기 제한 및 메세지를 자동삭제하는 법

큐 생성시 x-message-ttl, x-max-length 를 추가하면 된다.

예제)
QueueBuilder.nonDurable(cartProductV1RabbitMqProperties.getQueueName())
                .withArgument("x-message-ttl", cartProductV1RabbitMqProperties.getMessageTtl())
                .withArgument("x-max-length", cartProductV1RabbitMqProperties.getQueueMaxLength())
                .build();