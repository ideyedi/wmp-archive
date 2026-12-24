{% set base_port     = 80 %}
{% set project       = 'ad-web' %}

ldap:
  wmp:
    - ad-dev
    - sales-stratad

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    cluster_multicast_ip: 203.0.113.11
    scp_host: "192.168.0.253"
    scp_port: "2525"
