{% set lbstatus_file = 'lbStatusCheck.txt' %}
#{% set project = slspath.split('/') | join('-') %}

ldap:
  wmp:
    - pf-business

projects:
  ## This is the KEY to get this pillar data from state argument
  test03a:
    network: private
    lb:
      host: lb11.internal.example.org
    third_party:
      filebeat:
        tomcat: true
      cloudwatch:
        id: abcde
        key: 12345

    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
        - "-Xms4096m"
        - "-Xmx4096m"
        - "-XX:+UseParallelGC"
        - "-XX:-UseAdaptiveSizePolicy"
        - "-Dfile.path.lbstatus=/opt/test03a/run/{{ lbstatus_file }}"
        - "-Dlogging.path=/opt/test03a/logs"
        - "-Dnd.hostname={{ salt.grains.get('nodename') }}"
