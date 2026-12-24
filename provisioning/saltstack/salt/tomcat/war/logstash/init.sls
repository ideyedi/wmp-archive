{% set project = salt.pillar.get('project') %}

/opt/logstash/conf.d/{{ project }}.conf:
  file.managed:
    - source: salt://{{ slspath }}/tmpl/application.log.tmpl
    - makedirs: True
    - template: jinja

/opt/logstash/conf.d/tomcat-access.conf:
  file.managed:
    - source: salt://{{ slspath }}/tmpl/tomcat-access.conf.tmpl
    - makedirs: True
    - template: jinja

restart-logstash-for-{{ project }}:
  service.running:
    - name: logstash
    - enable: True
    - full_restart: True
    - watch:
      - /opt/logstash/conf.d/{{ project }}.conf
      - /opt/logstash/conf.d/tomcat-access.conf
