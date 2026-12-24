{% set tomcat_home = salt.pillar.get('tomcat:home') %}
{% set usr_dir = salt.pillar.get('wmp:usrdir') %}
{% set tomcat_ver = salt.pillar.get('tomcat:ver') %}
{% set tomcat_user = salt.pillar.get('tomcat:user') %}
{% set tomcat_group = salt.pillar.get('tomcat:group') %}

add_lib_{{ tomcat_home }}:
  file.recurse:
    - name: {{ usr_dir }}/{{ tomcat_ver }}/lib
    - source: salt://{{ slspath }}/src/{{ tomcat_ver }}/lib
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}
    - file_mode: 640
    - require:
      - symlink_{{ tomcat_home }}
