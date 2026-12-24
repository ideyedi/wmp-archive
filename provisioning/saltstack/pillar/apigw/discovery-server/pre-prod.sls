app:
  profile: pre-prod
  build:
    source: salt://build/prod/api-gateway/discovery-server
java:
  jar:
    opts:
      - --spring.profiles.active=pre-prod
      - --logging.file=/opt/eureka/log/discovery-server.log
