## environment variables

env:
{% if 'stg' in grains['nodename'] %}
  dir: staging
{% elif 'pre-prod' in grains['nodename'] %}
  dir: pre-prod
{% else %}
  dir: prod
{% endif %}

ubic:
{% if 'stg' in grains['nodename'] %}
  env: staging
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
  app: review
