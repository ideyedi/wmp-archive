{% set pp_config_overwrite = salt.pillar.get('pp_config_overwrite') %}
{% set project         = salt.pillar.get('project') %}
{% set project_lib_dir = '/opt/' ~ project ~ '/lib' %}
{% set pinpoint_ver    = salt.pillar.get('pinpoint:ver') %}
{% set tomcat_user     = salt.pillar.get('tomcat:user') %}
{% set tomcat_group    = salt.pillar.get('tomcat:group') %}
{% set env             = salt.pillar.get('env') %}

deploy_{{ pinpoint_ver }}:
  file.recurse:
    - name: {{ project_lib_dir }}/{{ pinpoint_ver }}
    - source: salt://{{ slspath }}/src/{{ pinpoint_ver }}
    - makedirs: True
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}

{% if pp_config_overwrite != 'disabled' %}
config_pinpoint:
  file.managed:
    - name: {{ project_lib_dir }}/{{pinpoint_ver }}/profiles/{{ env }}/pinpoint.config
    - source: salt://{{ slspath }}/tmpl/{{ pinpoint_ver }}/pinpoint.config.tmpl
    - user: {{ tomcat_user }}
    - group: {{ tomcat_user }}
    - template: jinja
    - makedirs: True
    - require:
        - file: deploy_{{ pinpoint_ver }}

{% endif %}

config_log4j:
  file.managed:
    - name: {{ project_lib_dir }}/{{pinpoint_ver }}/profiles/{{ env }}/log4j2.xml
    - source: salt://{{ slspath }}/tmpl/{{ pinpoint_ver }}/log4j2.xml.tmpl
    - user: {{ tomcat_user }}
    - group: {{ tomcat_user }}
    - template: jinja
    - makedirs: True

add_pinpoint_opts:
  file.managed:
    - name: /opt/{{ project }}/bin/setenv.d/pinpoint.sh
    - source: salt://{{ slspath }}/tmpl/pinpoint.sh.tmpl
    - replace: True
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}
    - makedirs: True
    - template: jinja
    - require:
        - file: config_log4j

# delete jennifer
delete_jennifer_opts:
  file.absent:
    - name: /opt/{{ project }}/bin/setenv2.sh

delete_jennifer_directory:
  file.absent:
    - name: /opt/jennifer
