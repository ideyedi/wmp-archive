## environment variables

env:
{% if 'stg' in grains['nodename'] %}
  dir: stg
{% elif 'pre-prod' in grains['nodename'] %}
  dir: pre-prod
{% else %}
  dir: prod
{% endif %}

ubic:
{% if 'stg' in grains['nodename'] %}
  env: staging
  port:
    - 8000
    - 9000
{% elif 'pre-prod' in grains['nodename'] %}
  env: pre-prod
  port:
    - 8000
{% else %}
  env: prod
  port:
    - 8000
    - 9000
{% endif %}
  app: event-admin-api
