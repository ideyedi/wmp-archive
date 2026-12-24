{% set project        = salt.pillar.get('project') %}
{% set ssl            = salt.pillar.get('projects:' ~ project ~ ':ssl') %}  
{% set cluster        = salt.pillar.get('projects:' ~ project ~ ':cluster') %}  
{% set samsung_pass   = salt.pillar.get('projects:' ~ project ~ ':samsung_pass') %}
{% set module_dic     = salt.pillar.get('projects:' ~ project ~ ':module') %}
{% set env            = salt.pillar.get('env') %}
{% set pinpoint_agent = salt.pillar.get('pinpoint_agent') %}

include:
  - .disable
  - tomcat
  - .skel
  - .manager
  - .jmx
  - .conf
  - .systemd
  - .logrotate
  {% if ssl %}
  - .ssl
  {% endif %}
  {% if samsung_pass %}
  - .samsung_pass 
  {% endif %}
  {% if module_dic %}
  {% for module_name, module_path in module_dic.items() %}
  - tomcat.module.{{ module_name }}
  {% endfor %}
  {% endif %}
  {% if pinpoint_agent == 'enable' %}
  - .pinpoint
  {% endif %}
  {% if pinpoint_agent == 'disable' %}
  - .pinpoint.disable
  {% endif %}
  - .deploy
  {% if env == 'prod' %}
  - .collectd
  {% endif %}
