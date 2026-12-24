app:
  profile: stg
  build:
    source: salt://build/stg/api-gateway/composite-api
java:
  jar:
    opts:
      - -spring.profiles.active=staging
      - --logging.file=/opt/composite/log/composite-api.log
