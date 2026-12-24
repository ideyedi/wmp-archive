app:
  profile: prod
  user: daemon
  build:
    source: salt://build/prod/api-gateway/config-server
java:
  jar:
    opts:
      - --spring.profiles.active=prod
      - --logging.file=/opt/eureka/log/config-server.log
