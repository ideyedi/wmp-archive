{%- set env            = salt.pillar.get('env') -%}
{%- set pinpoint_agent = salt.pillar.get('pinpoint_agent') -%}

include:
  - java
  - .binary
  - .conf
{% if pinpoint_agent == 'enable' %}
  - .pinpoint
{% endif %}
  - .systemd
  - .deploy
{% if env == 'prod' %}
  - .collectd
{% endif %}
