{% set project      = salt.pillar.get('project') %}                                                                                                                             
{% set tomcat_user  = salt.pillar.get('tomcat:user') %}
{% set tomcat_group = salt.pillar.get('tomcat:group') %}

/opt/{{ project }}/conf/wemakeprice.com_crt.pem:
  file.managed:
    - source: salt://{{ slspath }}/file/wemakeprice.com_crt.pem
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}

/opt/{{ project }}/conf/wemakeprice.com_key.pem:
  file.managed:
    - source: salt://{{ slspath }}/file/wemakeprice.com_key.pem
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}

/opt/{{ project }}/conf/COMODO_Chain_RootCA_Bundle.crt:
  file.managed:
    - source: salt://{{ slspath }}/file/COMODO_Chain_RootCA_Bundle.crt
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}
