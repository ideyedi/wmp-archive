{% set project = salt.pillar.get('project') %}
{% set profile = salt.pillar.get('profile') %}
{% if profile == '' %}
    {% set profile = 'prod' %}
{% endif %}

## static pillar data
{% set tomcat_user  = salt.pillar.get('tomcat:user') %}
{% set tomcat_group = salt.pillar.get('tomcat:group') %}

change_jar1:
  file.managed:
    - name: /usr/lib/jvm/java-8-oracle/jre/lib/security/US_export_policy.jar
    - source: salt://{{ slspath }}/tmpl/US_export_policy.jar.tmpl
    - makedirs: True
    - user: root
    - group: root
    - template: jinja

change_jar2:
  file.managed:
    - name: /usr/lib/jvm/java-8-oracle/jre/lib/security/local_policy.jar
    - source: salt://{{ slspath }}/tmpl/local_policy.jar.tmpl
    - makedirs: True
    - user: root
    - group: root
    - template: jinja



scp_deploy:
  file.recurse:
    - name: /opt/{{ project }}/scp
    - source: salt://{{ slspath }}/scp
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}
    - makedirs: True
    - unless:
      - ls /opt/{{ project }}/scp



/opt/{{ project }}/scp/scpdb_agent.ini:
  file.managed:
    - source: salt://{{ slspath }}/tmpl/scpdb_agent.ini.tmpl
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}
    - makedirs: True
    - template: jinja
    - require:
      - scp_deploy


/etc/ld.so.conf.d/penta.conf:
  file.managed:
    - user: root
    - contents: /opt/{{ project }}/scp



/sbin/ldconfig:
  cmd.run:
    - user: root
    - onlyif: test -d /etc/ld.so.conf.d/penta.conf
