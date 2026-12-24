app:
  profile: pre-prod
  build:
    source: salt://build/prod/api-gateway/composite-api
java:
  jar:
    opts:
      - -spring.profiles.active=pre-prod
      - --logging.file=/opt/composite/log/composite-api.log
