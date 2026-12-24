app:
  profile: prod
  user: daemon
  build:
    source: salt://build/prod/api-gateway/composite-api
java:
  jar:
    opts:
      - -spring.profiles.active=prod
      - --logging.file=/opt/composite/log/composite-api.log
