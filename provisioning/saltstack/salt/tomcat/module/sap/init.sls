{% set project      = salt.pillar.get('project') %}
{% set sap_version  = salt.pillar.get('projects:' ~ project ~ ':sap_version')|default('721.800', true) %}
{% set tomcat_user  = salt.pillar.get('tomcat:user') %}
{% set tomcat_group = salt.pillar.get('tomcat:group') %}

deploy_sap_{{ project }}:
  file.managed:
    - name: /opt/{{ project }}/sap/libsapjco3.so
    - source: salt://{{ slspath }}/src/{{ sap_version }}/libsapjco3.so
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}
    - makedirs: True
