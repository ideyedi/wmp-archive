{% set project      = salt.pillar.get('project') %}                                                                                                                             
{% set tomcat_user  = salt.pillar.get('tomcat:user') %}
{% set tomcat_group = salt.pillar.get('tomcat:group') %}

make_ssl_dir:
  cmd.run:
    - name: mkdir -p /opt/ssl

/opt/ssl/wemakeprice.com_crt.pem:
  file.managed:
    - source: salt://{{ slspath }}/file/wemakeprice.com_crt.pem
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}
    - require:
      - cmd: make_ssl_dir 

/opt/ssl/wemakeprice.com_key.pem:
  file.managed:
    - source: salt://{{ slspath }}/file/wemakeprice.com_key.pem
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}
    - require:
      - cmd: make_ssl_dir 
