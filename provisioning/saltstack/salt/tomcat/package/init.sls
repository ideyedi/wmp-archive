{% set tomcat_ver = salt.pillar.get('tomcat:ver') %}

install_pkgs:
  pkg.installed:
    - refresh: True
    - pkgs:
      - libcap-dev
      - build-essential
      - libapr1-dev
      - libssl-dev
      - libexpat1-dev
    - require:
      - decompress_jsvc
    - onchanges:
      - decompress_{{ tomcat_ver }}
