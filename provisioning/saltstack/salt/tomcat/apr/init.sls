{% set usr_dir = salt.pillar.get('wmp:usrdir') %}
{% set tomcat_ver = salt.pillar.get('tomcat:ver') %}
{% set tomcat_binary_dir = usr_dir ~ '/' ~ tomcat_ver %}
{% set java_home = salt.pillar.get('java:home') %}
{% set apr_dir = 'tomcat-native' %}

pre_pkgs:
  pkg.installed:
    - pkgs:
      - libapr1-dev
      - libssl-dev
    - unless:
      - test -d /usr/local/apr/lib

prepare_apr:
  file.directory:
    - name: {{ tomcat_binary_dir}}/bin/{{ apr_dir }}
    - makedirs: True
    - require:
      - pkg: pre_pkgs

decompress_apr:
  cmd.run:
    - name: tar -zxvf tomcat-native.tar.gz -C {{ apr_dir }} --strip-components=1 1> /dev/null
    - cwd: {{ tomcat_binary_dir }}/bin
    - onchanges:
      - file: prepare_apr

configure_apr:
  cmd.run:
    - name: ./configure 1> /dev/null
    - cwd: {{ tomcat_binary_dir }}/bin/{{ apr_dir }}/native
    - env:
      - JAVA_HOME: {{ java_home }}
    - onchanges:
      - decompress_apr

make_apr:
  cmd.run:
    - name: make 1> /dev/null
    - cwd: {{ tomcat_binary_dir }}/bin/{{ apr_dir }}/native
    - onchanges:
      - configure_apr

make_install_apr:
  cmd.run:
    - name: make install 1> /dev/null
    - cwd: {{ tomcat_binary_dir }}/bin/{{ apr_dir }}/native
    - onchanges:
      - make_apr
