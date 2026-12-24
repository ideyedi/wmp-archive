## environment variables

env:
{% if 'stg' in grains['nodename'] %}
  url: jenkins-deploy.internal.example.org
  dir: staging
{% elif 'pre-prod' in grains['nodename'] %}
  url: internal.example.org
  dir: pre-prod
{% else %}
  url: jenkins-build.internal.example.com
  dir: prod
{% endif %}
  app: personal-info-log

ubic:
{% if 'stg' in grains['nodename'] %}
  env: stg
  port:
    - 8010
    - 9010
{% elif 'pre-prod' in grains['nodename'] %}
  env: pre-prod
  port:
    - 8010
{% else %}
  env: prod
  port:
    - 8010
    - 9010
{% endif %}
  app: personal-info-log
