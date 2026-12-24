{% set usr_dir = salt.pillar.get('wmp:usrdir') %}
{% set tomcat_home = salt.pillar.get('tomcat:home') %}
{% set tomcat_ver = salt.pillar.get('tomcat:ver') %}
{% set tomcat_user = salt.pillar.get('tomcat:user') %}
{% set tomcat_group = salt.pillar.get('tomcat:group') %}
{% set jsvc_src_dir = 'commons-daemon' %}
{% set tomcat_binary_dir = usr_dir ~ '/' ~ tomcat_ver %}

include:
  - java

deploy_{{ tomcat_ver }}:
  file.managed:
    - name: {{ usr_dir }}/src/{{ tomcat_ver }}.tar.gz
    - source: salt://{{ slspath }}/src/{{ tomcat_ver }}/{{ tomcat_ver }}.tar.gz
    - makedirs: True
    - require:
      - sls: java

decompress_{{ tomcat_ver }}:
  cmd.run:
    - name: tar -xzf {{ tomcat_ver }}.tar.gz -C ../ 1>/dev/null
    - cwd: {{ usr_dir }}/src
    - onchanges:
      - deploy_{{ tomcat_ver }}

delete_tomcat_manager_app:
  file.absent:
    - name: {{ tomcat_binary_dir }}/webapps/manager
    - require:
      - cmd: decompress_{{ tomcat_ver }}

prepare_decompress_jsvc:
  file.directory:
    - name: {{ tomcat_binary_dir }}/bin/{{ jsvc_src_dir }}
    - makedirs: True
    - onchanges:
      - cmd: decompress_{{ tomcat_ver }}

decompress_jsvc:
  cmd.run:
    - name: tar xzf commons-daemon-native.tar.gz -C {{ jsvc_src_dir }} --strip-components=1 1> /dev/null
    - cwd: {{ tomcat_binary_dir }}/bin
    - onchanges:
      - cmd: decompress_{{ tomcat_ver }}
    - require:
      - file: prepare_decompress_jsvc

copy_configure_jsvc:
  file.managed:
    - name: {{ tomcat_binary_dir }}/bin/{{ jsvc_src_dir }}/unix/configure-jsvc.sh
    - source: salt://{{ slspath }}/src/{{ tomcat_ver }}/configure-jsvc.sh.tmpl
    - template: jinja
    - onchanges:
      - decompress_jsvc

configure_jsvc:
  cmd.run:
    - name: bash configure-jsvc.sh
    - cwd: {{ tomcat_binary_dir }}/bin/{{ jsvc_src_dir }}/unix
    - onchanges:
      - copy_configure_jsvc

make_jsvc:
  cmd.run:
    - name: make 1> /dev/null
    - cwd: {{ tomcat_binary_dir }}/bin/{{ jsvc_src_dir }}/unix
    - onchanges:
      - configure_jsvc

deploy_jsvc:
  cmd.run:
    - name: cp jsvc {{ tomcat_binary_dir }}/bin
    - cwd: {{ tomcat_binary_dir }}/bin/{{ jsvc_src_dir }}/unix
    - onchanges:
      - make_jsvc

ownership_tomcat:
  file.directory:
    - name: {{ tomcat_binary_dir }}
    - user: {{ tomcat_user }}
    - group: {{ tomcat_group }}
    - recurse:
      - user
      - group
    - require:
      - decompress_{{ tomcat_ver }}

symlink_{{ tomcat_home }}:
  file.symlink:
    - name: {{ tomcat_home }}
    - target: {{ tomcat_binary_dir }}
    - makedirs: True
    - force: True
    - require:
      - ownership_tomcat

## for exception handle
remove_{{ tomcat_ver }}:
  cmd.run:
    - name: rm -f {{ usr_dir }}/{{ tomcat_ver }}.tar.gz
    - onfail:
      - cmd: decompress_{{ tomcat_ver }}

remove_jsvc_configure:
  cmd.run:
    - name: rm -f {{ tomcat_binary_dir }}/bin/{{ jsvc_src_dir }}/unix/configure-jsvc.sh
    - onfail:
      - cmd: make_jsvc
