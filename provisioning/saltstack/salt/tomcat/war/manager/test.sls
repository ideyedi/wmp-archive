## state pillar arguments
{% set project = salt.pillar.get('project') %}

## static pillar data
{% set tomcat_ver   = salt.pillar.get('tomcat:ver') %}
{% set tomcat_user  = salt.pillar.get('tomcat:user') %}
{% set tomcat_group = salt.pillar.get('tomcat:group') %}

/opt/{{ project }}/webapps/manager:
  file.recurse:
    - source: salt://tomcat/src/{{ tomcat_ver }}/webapps/manager
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}
    - include_empty: True
    - makedirs: True
    - clean: True
    - exclude_pat: META-INF/context.xml

/opt/{{ project }}/webapps/manager/META-INF/context.xml:
  file.managed:
    - source: salt://{{ slspath }}/tmpl/context.xml.tmpl
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}
    - makedirs: True
    - template: jinja
    - require:
      - /opt/{{ project }}/webapps/manager

/opt/{{ project }}/conf/tomcat-users.xml:
  file.managed:
    - source: salt://{{ slspath }}/tmpl/tomcat-users.xml.tmpl
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}
    - makedirs: True
    - template: jinja
    - require:
      - /opt/{{ project }}/webapps/manager/META-INF/context.xml
