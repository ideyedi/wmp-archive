{% set project       = salt.pillar.get('project') %}
{% set tomcat_user   = salt.pillar.get('tomcat:user') %}
{% set tomcat_group  = salt.pillar.get('tomcat:group') %}
{% set logrotate_dic = salt.pillar.get('tomcat:logrotate') %}

logrotate_pkgs:
  pkg.installed:
    - pkgs:
      - gzip
      - logrotate

{% for logname, value_dic in logrotate_dic.items() %}
{% set logname_wo_ext = logname.split('.')[0] %}
{% set logrotate_config = '/opt/' ~ project ~ '/conf/logrotate-' ~ logname_wo_ext ~ '.conf' %}

{{ logrotate_config }}:
  file.managed:
    - source: salt://{{ slspath }}/tmpl/logrotate-conf.tmpl
    - user: root
    - group: root
    - mode: 640
    - template: jinja
    - context:
        logname : {{ logname }}
    - require:
      - pkg: logrotate_pkgs

/etc/cron.d/logrotate-{{ project }}-{{ logname_wo_ext }}:
  file.managed:
    - source: salt://{{ slspath }}/tmpl/logrotate-cron.tmpl
    - user: root
    - group: root
    - mode: 640
    - template: jinja
    - context:
        logrotate_config: {{ logrotate_config }}
    - require:
      - file: {{ logrotate_config }}

{% endfor %}
