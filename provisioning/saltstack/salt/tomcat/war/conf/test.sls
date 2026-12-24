{% set project      = salt.pillar.get('project') %}
{% set tomcat_user  = salt.pillar.get('tomcat:user') %}
{% set tomcat_group = salt.pillar.get('tomcat:group') %}

/root/server.xml:
  file.managed:
    - source: salt://{{ slspath }}/tmpl/server.xml2.tmpl
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}
    - mode: 440
    - template: jinja

/root/context.xml:
  file.managed:
    - source: salt://{{ slspath }}/tmpl/context.xml2.tmpl
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}
    - mode: 440
    - template: jinja
