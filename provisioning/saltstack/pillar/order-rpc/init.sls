dir:
  app: order-rpc
{% if 'stg' in grains['nodename'] %}
  env: stg 
  l4: localhost
{% elif 'pre-prod' in grains['nodename'] %}
  env: pre-prod
  l4: 192.168.250.213
{% else %}
  env: prod
  l4: 192.168.250.213
{% endif %}
