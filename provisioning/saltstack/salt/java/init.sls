{% set usr_dir    = salt.pillar.get('wmp:usrdir') %}
{% set openjdk = salt.pillar.get('openjdk') %}

env_file_remove:
  file.absent:
    - names:
      - /etc/profile.d/jdk11.csh
      - /etc/profile.d/jdk11.sh

{% if openjdk == 'use' %}

deploy_java_jdk11:
  file.managed:
    - name: {{ usr_dir }}/src/OpenJDK11U-jdk_x64_linux_11.0.10_9.tar.gz
    - source: salt://{{ slspath }}/src/OpenJDK11U-jdk_x64_linux_11.0.10_9.tar.gz
    - mkdir: true

environment_file_jdk11:
  file.managed:
    - names:
      - /etc/profile.d/jdk.csh:
        - source: salt://{{ slspath }}/src/jdk11.csh
      - /etc/profile.d/jdk.sh:
        - source: salt://{{ slspath }}/src/jdk11.sh

create_path1_jdk11:
  file.directory:
    - name: /usr/lib/jvm/
    - makedir: True

{% if not salt['file.directory_exists' ]('/usr/lib/jvm/java-11-openjdk') %}
extract_jdk11:
  archive.extracted:
    - name: {{ usr_dir }}/src/
    - source: {{ usr_dir }}/src/OpenJDK11U-jdk_x64_linux_11.0.10_9.tar.gz
    - user: root
    - group: root

directory_name_jdk11:
  file.rename:
    - name: /usr/lib/jvm/java-11-openjdk
    - source: {{ usr_dir }}/src/openjdk-11.0.10_9
    - force: true
{% endif %}

create_symlink_jdk11:
  file.symlink:
    - name: /usr/bin/java
    - target: /usr/lib/jvm/java-11-openjdk/bin/java
    - force: true

{% else %}

deploy_java_jdk:
  file.managed:
    - name: {{ usr_dir }}/src/jdk-8u201-linux-x64.tar.gz
    - source: salt://{{ slspath }}/src/jdk-8u201-linux-x64.tar.gz
    - mkdir: true

environment_file_jdk:
  file.managed:
    - names:
      - /etc/profile.d/jdk.csh:
        - source: salt://{{ slspath }}/src/jdk.csh
      - /etc/profile.d/jdk.sh:
        - source: salt://{{ slspath }}/src/jdk.sh

create_path1_jdk:
  file.directory:
    - name: /usr/lib/jvm/
    - makedir: True

{% if not salt['file.directory_exists' ]('/usr/lib/jvm/java-8-oracle') %}
extract_jdk:
  archive.extracted:
    - name: {{ usr_dir }}/src
    - source: {{ usr_dir }}/src/jdk-8u201-linux-x64.tar.gz
    - user: root
    - group: root

directory_name_jdk:
  file.rename:
    - name: /usr/lib/jvm/java-8-oracle
    - source: {{ usr_dir }}/src/jdk1.8.0_201
    - force: true
{% endif %} 

create_symlink_jdk:
  file.symlink:
    - name: /usr/bin/java
    - target: /usr/lib/jvm/java-8-oracle/bin/java
    - force: true

{% endif %}
