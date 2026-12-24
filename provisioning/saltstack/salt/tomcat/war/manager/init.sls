## state pillar arguments
{% set project = salt.pillar.get('project') %}

## static pillar data
{% set tomcat_ver   = salt.pillar.get('tomcat:ver') %}
{% set tomcat_user  = salt.pillar.get('tomcat:user') %}
{% set tomcat_group = salt.pillar.get('tomcat:group') %}

delete_tomacat_manager:
  file.absent:
    - name: /opt/{{ project }}/webapps/manager
