{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set base_port = 8080 %}
projects:
  ## This is the KEY to get this pillar data from state argument
  promotion-deal-except:
    proxy:
      port: 80
    network: public
    lb:
      host: lb01.internal.example.org
    post_hooks:
      - sleep 60
    lbstatus_file: {{ lbstatus_file }}
    ssl: off
    third_party:
      jennifer:
        version: 5.4.0.5
        host: 172.16.0.216
        port: 2070

    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
        - "-Xms6144m"
        - "-Xmx6144m"
        - "-Xss256k"
        - "-Dlogging.path=$CATALINA_BASE/logs"
        - "-Dport={{ base_port }}"
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Dlogging.path=/opt/promotion-deal-except/logs"
        - "-Dsun.java.command=--statusfile=/opt/promotion-deal-except/run/{{ lbstatus_file }}"
    conf:
      Service:
        Connector:
          port: {{ base_port }}
