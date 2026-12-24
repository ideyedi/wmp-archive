## static pillar data
{% set project      = salt.pillar.get('project') %}
{% set tomcat_user  = salt.pillar.get('tomcat:user')  %}
{% set tomcat_group = salt.pillar.get('tomcat:group') %}

/opt/{{ project }}:
  file.recurse:
    - source: salt://{{ slspath }}/sample
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}
    - file_mode: 640
    - dir_mode: 755
    - include_empty: True
    - makedirs: True
