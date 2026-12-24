## state pillar arguments
{% set project = salt.pillar.get('project') %}
{% set profile = salt.pillar.get('profile') %}
{% set deploy_method = salt.pillar.get('deploy_method') %}
{% if profile == '' %}
    {% set profile = 'prod' %}
{% endif %}

{% if deploy_method == 'rolling' %}
{% set lbstatus_file = salt.pillar.get('projects:' ~ project ~ ':lbstatus_file') %}

first-disable-instance-{{ project }}:
  file.managed:
    - name: /opt/{{ project }}/run/{{ lbstatus_file }}
    - makedirs: True
    - contents:
      - disable

{% endif %}
