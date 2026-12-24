{% set project     = salt.pillar.get('project') %}
{% set tomcat_port = salt.pillar.get('projects:' ~ project ~ ':conf:Service:Connector:port') %}

include:
  - collectd

deploy-collectd-default-config:
  file.managed:
    - name: /etc/default/collectd
    - source: salt://{{ slspath }}/conf/collectd
    - makedirs: True
    - require:
      - sls: collectd

{{ project }}-deploy-jmx-config:
  file.managed:
    - name: /etc/collectd/collectd.conf.d/jmx_{{ tomcat_port }}.conf
    - source: salt://{{ slspath }}/conf/tmpl/jmx.tmpl
    - template: jinja
    - makedirs: True
    - require:
      - deploy-collectd-default-config

{{ project }}-restart-collectd-by-jmx-conf:
  service.running:
    - name: collectd
    - enable: True
    - full_restart: True
    - watch:
      - file: /etc/collectd/collectd.conf.d/jmx_{{ tomcat_port }}.conf
      - file: /etc/default/collectd
