{% set project      = salt.pillar.get('project') %}                                                                                                                             
{% set scp_service  = salt.pillar.get('projects:' ~ project ~ ':scp_service')|default('scp', true) %}   
{% set tomcat_user  = salt.pillar.get('tomcat:user') %}
{% set tomcat_group = salt.pillar.get('tomcat:group') %}

deploy_scp_{{ project }}:
  file.recurse:
    - name: /opt/{{ project }}/scp
    - source: salt://{{ slspath }}/src/{{ scp_service }}
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}
    - include_empty: True
    - makedirs: True

deploy_scp_conf_{{ project }}:
  file.managed:
    - name: /opt/{{ project }}/scp/scpdb_agent.ini
    - source: salt://{{ slspath }}/tmpl/{{ scp_service }}.tmpl
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}
    - include_empty: True
    - makedirs: True
    - template: jinja
    - require:
      - file: deploy_scp_{{ project }}
