## state pillar arguments
{% set project = salt.pillar.get('project') %}
{% set profile = salt.pillar.get('profile') %}
{% set deploy_method = salt.pillar.get('deploy_method') %}
{% if profile == '' %}
    {% set profile = 'prod' %}
{% endif %}

## static pillar data
{% set tomcat_user   = salt.pillar.get('tomcat:user') %}
{% set tomcat_group  = salt.pillar.get('tomcat:group') %}
{% set test_cases    = salt.pillar.get('projects:' ~ project ~ ':test_cases') %}
{% set jenkins_build = salt.pillar.get('jenkins:build-web') %}

{% if deploy_method == 'rolling' %}
{% set lbstatus_file = salt.pillar.get('projects:' ~ project ~ ':lbstatus_file') %}
{% set tomcat_port   = salt.pillar.get('projects:' ~ project ~ ':conf:Service:Connector:port') %}
{% set proxy_port    = salt.pillar.get('projects:' ~ project ~ ':proxy:port') %}
{% set service_port  = proxy_port | default(tomcat_port, true) %}
{% set network_type  = salt.pillar.get('projects:' ~ project ~ ':network') | default('public', true) %}
{% set service_ip    = salt.network.ip_addrs(type=network_type)[0] %}
{% set lb_host       = salt.pillar.get('projects:' ~ project ~ ':lb:host') | default('lb01.internal.example.org', true) %}

include:
  - perl.wmp-slb-checkmember
  - bash.scripts.wait-tomcat-empty

disable-instance-{{ project }}:
  file.managed:
    - name: /opt/{{ project }}/run/{{ lbstatus_file }}
    - contents:
      - disable
    - require:
      - sls: perl.wmp-slb-checkmember

wait-{{ project }}-{{ service_port }}-disabled:
  cmd.run:
    - name: /wmp/bin/check-slb-member-stats.pl --lb-host {{ lb_host }} --member {{ service_ip }} --port {{ service_port }} --expect down
    - onchanges:
      - file: disable-instance-{{ project }}

{% if service_ip == '192.168.250.14' %}
wait-active-session-netstat-{{ project }}-{{ service_port }}:
  cmd.run:
    - name: /wmp/bin/wait-tomcat-empty.sh
    - require:
      - sls: bash.scripts.wait-tomcat-empty
      - cmd: wait-{{ project }}-{{ service_port }}-disabled
    - require_in:
      - service: stop-{{ project }}

{% else %}
wait-active-session-f5-{{ project }}-{{ service_port }}:
  cmd.run:
    - name: /wmp/bin/check-slb-connection.pl --lb-host {{ lb_host }} --member {{ service_ip }} --port {{ service_port }}
    - require:
      - sls: perl.wmp-slb-checkmember
      - cmd: wait-{{ project }}-{{ service_port }}-disabled
    - require_in:
      - service: stop-{{ project }}
{% endif %}

{% endif %}

stop-{{ project }}:
  service.dead:
    - name: {{ project }}

/opt/{{ project }}/webapps/ROOT.war:
  file.managed:
    - source:      {{ jenkins_build }}/{{ profile }}/{{ project }}/latest-build
    - source_hash: {{ jenkins_build }}/{{ profile }}/{{ project }}/latest-build.md5
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }} 
    - makedirs: True
    - require:
      - service: stop-{{ project }}

{% set war_md5 = salt.file.get_sum('/opt/' ~ project ~ '/ROOT.war', form='md5') %}

start-{{ project }}:
  service.running:
    - name: {{ project }}
    - enable: True
    - reload: True
    - require:
      - file: /opt/{{ project }}/webapps/ROOT.war

{% for test_dic in test_cases %}
http-test-case-{{ test_dic.uri }}:
  http.query:
    - name: {{ test_dic.uri }}
    - status: {{ test_dic.code }}
{% if test_dic.wait_for is defined %}
    - wait_for: {{ test_dic.wait_for }}
    - request_interval: {{ test_dic.request_interval }}
{% endif %}
{% if test_dic.expect is defined %}
    - match: "{{ test_dic.expect }}"
    - match_type: pcre
    - require:
      - service: start-{{ project }}
{% endif %}
{% endfor %}

{% set post_hooks = salt.pillar.get('projects:' ~ project ~ ':post_hooks') %}
{% if post_hooks is defined %}
{% for p_hook in post_hooks %}
post-hook-for-{{ project }}-{{ p_hook }}:
  cmd.run:
    - name: {{ p_hook }}
{% for test_dic in test_cases %}
    - require:
      - http: http-test-case-{{ test_dic.uri }}
{% endfor %}

{% endfor %}
{% endif %}

{% if deploy_method == 'rolling' %}
enable-instance-{{ project }}:
  file.managed:
    - name: /opt/{{ project }}/run/{{ lbstatus_file }}
    - contents:
      - enable
    - require:
      - start-{{ project }}

{% for test_dic in test_cases %}
      - http-test-case-{{ test_dic.uri }}
{% endfor %}

wait-{{ project }}-{{ service_port }}-enabled:
  cmd.run:
    - name: /wmp/bin/check-slb-member-stats.pl --lb-host {{ lb_host }} --member {{ service_ip }} --port {{ service_port }} --expect up
    - require:
      - enable-instance-{{ project }}
    - onfail_in:
      - remove_war

{% endif %}

## on fail
remove_war:
  cmd.run:
    - name: rm /opt/{{ project }}/webapps/ROOT.war
    - onfail:
      - start-{{ project }}
