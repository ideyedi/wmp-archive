{% set project        = salt.pillar.get('project') %}
{% set profile        = salt.pillar.get('profile') %}
{% set deploy_dir     = salt.pillar.get('projects:' ~ project ~ ':deploy_dir') %}
{% set excute_dir     = salt.pillar.get('projects:' ~ project ~ ':excute_dir') %}
{% set excute_jar     = salt.pillar.get('projects:' ~ project ~ ':excute_jar') %}
{% set user           = salt.pillar.get('projects:' ~ project ~ ':user') %}
{% set group          = salt.pillar.get('projects:' ~ project ~ ':group') %}
{% set deploy_method  = salt.pillar.get('deploy_method') %}

{% if deploy_method == 'rolling' %}
{% set lbstatus_file  = salt.pillar.get('projects:' ~ project ~ ':lbstatus_file') %}
{% set service_port   = salt.pillar.get('projects:' ~ project ~ ':conf:port') %}
{% set network_type   = salt.pillar.get('projects:' ~ project ~ ':network') | default('public', true) %}
{% set service_ip     = salt.network.ip_addrs(type=network_type)[0] %}
{% set lb_host        = salt.pillar.get('projects:' ~ project ~ ':lb:host') | default('lb11.internal.example.org', true) %}

include:
  - perl.wmp-slb-checkmember

disable-instance-{{ project }}:
  file.managed:
    - name: /opt/{{ project }}/run/{{ lbstatus_file }}
    - user: {{ user }}
    - group: {{ group }}
    - contents:
      - disable
    - require:
      - sls: perl.wmp-slb-checkmember

wait-{{ project }}-{{ service_port }}-disabled:
  cmd.run:
    - name: /wmp/bin/check-slb-member-stats.pl --lb-host {{ lb_host }} --member {{ service_ip }} --port {{ service_port }} --expect down
    - onchanges:
      - file: disable-instance-{{ project }}

wait-active-session-f5-{{ project }}-{{ service_port }}:
  cmd.run:
    - name: /wmp/bin/check-slb-connection.pl --lb-host {{ lb_host }} --member {{ service_ip }} --port {{ service_port }}
    - require:
      - sls: perl.wmp-slb-checkmember
      - cmd: wait-{{ project }}-{{ service_port }}-disabled
    - require_in:
      - service: stop_{{ project }}

{% endif %}

stop_{{ project }}:
  service.dead:
    - name: {{ project }}

copy_source:
  file.managed:
    - name: {{ excute_dir }}/{{ excute_jar }}
    - source: {{ deploy_dir }}/{{ excute_jar }}
    - user: {{ user }}
    - group: {{ group }}

start_{{ project }}:
  service.running:
    - name: {{ project }}
    - enable: True
    - reload: True
    - require:
      - file: {{ excute_dir }}/{{ excute_jar }}

status_{{ project }}:
  cmd.run:
    - name: sleep 120; if [ $(systemctl is-active {{ project }}) == 'active' ]; then exit 0; else exit 1; fi;
    - require:
      - service: start_{{ project }}

{% if deploy_method == 'rolling' %}
enable-instance-{{ project }}:
  file.managed:
    - name: /opt/{{ project }}/run/{{ lbstatus_file }}
    - contents:
      - enable
    - require:
      - start_{{ project }}

wait-{{ project }}-{{ service_port }}-enabled:
  cmd.run:
    - name: /wmp/bin/check-slb-member-stats.pl --lb-host {{ lb_host }} --member {{ service_ip }} --port {{ service_port }} --expect up
    - require:
      - enable-instance-{{ project }}

{% endif %}
