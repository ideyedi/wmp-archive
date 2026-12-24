{% set project       = salt.pillar.get('project') %}
{% set jennifer_ver  = salt.pillar.get('projects:' ~ project ~ ':third_party:jennifer:version')|default('5.4.0', true) %}
{% set jennifer_tar  = 'jennifer.' ~ jennifer_ver ~ '.tar.gz' %}
{% set jennifer_dir  = '/opt/jennifer' %}
{% set tomcat_user   = salt.pillar.get('tomcat:user') %}
{% set hostname      = salt.grains.get('nodename') %}
{% set instance_name = hostname.split('.') | join('_')|replace("_wemakeprice_org","") %}

jennifer_source:
  file.managed:
    - name: {{ jennifer_dir }}/{{ jennifer_tar }}
    - source: salt://{{ slspath }}/src/{{ jennifer_tar }}
    - user: {{ tomcat_user }}
    - group: {{ tomcat_user }}
    - makedirs: True

decompress_jennifer:
  cmd.run:
    - name: tar xvf {{ jennifer_tar }}
    - cwd: {{ jennifer_dir }}
    - onchanges:
      - jennifer_source

ownership_jennifer:
  file.directory:
    - name: {{ jennifer_dir }}
    - user: {{ tomcat_user }}
    - group: {{ tomcat_user }}
    - recurse:
      - user
      - group
    - reuiqre:
      - decompress_jennifer
    - onchanges:
      - decompress_jennifer

# to see from here
{{ jennifer_dir }}/agent.java/conf/{{ instance_name }}.conf:
  file.managed:
    - source: salt://{{ slspath }}/tmpl/jennifer.conf.tmpl
    - user: {{ tomcat_user }}
    - group: {{ tomcat_user }}
    - makedirs: True
    - template: jinja
    - require:
      - ownership_jennifer

/opt/{{ project }}/bin/setenv2.sh:
  file.managed:
    - source: salt://{{ slspath }}/tmpl/setenv2.sh.tmpl
    - user: {{ tomcat_user }}
    - group: {{ tomcat_user }}
    - makedirs: True
    - template: jinja
    - require:
      - {{ jennifer_dir }}/agent.java/conf/{{ instance_name }}.conf
