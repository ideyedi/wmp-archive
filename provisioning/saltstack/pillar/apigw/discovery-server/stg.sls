app:
  profile: stg
  build:
    source: salt://build/stg/api-gateway/discovery-server
java:
  jar:
    opts:
      - --spring.profiles.active=staging
      - --logging.file=/opt/eureka/log/discovery-server.log
