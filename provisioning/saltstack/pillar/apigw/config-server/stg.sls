app:
  profile: stg
  build:
    source: salt://build/stg/api-gateway/config-server
java:
  jar:
    opts:
      - --spring.profiles.active=staging
      - --logging.file=/opt/eureka/log/config-server.log
