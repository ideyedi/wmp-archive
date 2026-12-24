{% set lbstatus_file = 'lbStatusCheck.txt' %} 
{% set base_port = 8080 %}
projects:
  ## This is the KEY to get this pillar data from state argument
  member-api:
    lbstatus_file: {{ lbstatus_file }}
    domain:  internal.example.com
    third_party:
      jennifer:
        version: 5.4.0.5
        host: 172.16.0.216
        port: 1030

    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
        - "-Xms1024m"
        - "-Xmx2024m"
        - "-Dlogging.path=$CATALINA_BASE/logs"
        - "-Dsun.net.client.defaultConnectTimeout=10000"
        - "-Dsun.net.client.defaultReadTimeout=10000" 
        - "-Dport={{ base_port }}"
