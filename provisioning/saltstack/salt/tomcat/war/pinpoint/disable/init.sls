{% set project         = salt.pillar.get('project') %}
{% set project_lib_dir = '/opt/' ~ project ~ '/lib' %}
{% set pinpoint_ver    = salt.pillar.get('pinpoint:ver') %}
{% set env             = salt.pillar.get('env') %}

delete_pinpoint_config:
  file.absent:
    - name: /opt/{{ project }}/bin/setenv.d/pinpoint.sh

    
