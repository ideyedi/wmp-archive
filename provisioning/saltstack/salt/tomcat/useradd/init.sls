{% set tomcat_user  = salt.pillar.get('tomcat:user') %}
{% set tomcat_id    = salt.pillar.get('tomcat:id') %}
{% set tomcat_shell = salt.pillar.get('tomcat:shell') %}

create_tomcat_group:
  group.present:
    - name: {{ tomcat_user }}
    - gid: {{ tomcat_id }}

create_tomcat_user:
  user.present:
    - name: {{ tomcat_user }}
    - uid: {{ tomcat_id }}
    - gid: {{ tomcat_id }}
    - createhome: False
    - shell: {{ tomcat_shell }}
    - require:
      - create_tomcat_group
