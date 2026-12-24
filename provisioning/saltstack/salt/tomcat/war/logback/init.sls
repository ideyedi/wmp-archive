{% set project           = salt.pillar.get('project') %}
{% set tomcat_ver        = salt.pillar.get('tomcat:ver') %}
{% set tomcat_user       = salt.pillar.get('tomcat:user') %}
{% set tomcat_group      = salt.pillar.get('tomcat:group') %}
{% set usr_dir           = salt.pillar.get('wmp:usrdir') %}
{% set tomcat_binary_dir = usr_dir ~ '/' ~ tomcat_ver %}

deploy-tomcat-juli-for-logback:
  file.managed:
    - name: {{ tomcat_binary_dir }}/bin/tomcat-juli.jar
    - source: {{ slspath }}/src/{{ tomcat_ver }}/bin/tomcat-juli.jar
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}



