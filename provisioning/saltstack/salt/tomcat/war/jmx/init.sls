## static pillar data
{% set project       = salt.pillar.get('project') %}
{% set jmx_user_file = salt.pillar.get('projects:' ~ project ~ ':jmx:user-file') %}
{% set jmx_pass_file = salt.pillar.get('projects:' ~ project ~ ':jmx:pass-file') %}
{% set tomcat_user   = salt.pillar.get('tomcat:user') %}
{% set tomcat_group  = salt.pillar.get('tomcat:group') %}

deploy_jmx_user:
  file.managed:
    - name: /opt/{{ project }}/conf/{{ jmx_user_file }}
    - source: salt://{{ slspath }}/tmpl/jmx.user.tmpl
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}
    - mode: 400
    - template: jinja

deploy_jmx_pass:
  file.managed:
    - name: /opt/{{ project }}/conf/{{ jmx_pass_file }}
    - source: salt://{{ slspath }}/tmpl/jmx.pass.tmpl
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}
    - mode: 400
    - template: jinja
    - require:
      - /opt/{{ project }}/conf/{{ jmx_user_file }}
