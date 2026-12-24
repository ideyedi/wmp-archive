{% set ipv4s = salt.grains.get('ipv4') %}

{% for ip in ipv4s %}
{% if salt.network.is_private ip %}
prv_ip: {{ ip }}
{% endif %}
{% endfor %}

