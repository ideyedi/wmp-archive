{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set project = slspath.split('/') | join('-') %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    network: private
    lb:
      host: lb11.internal.example.org

    third_party:
      elasticsearch:
        ver: elasticsearch-6.4.2
        clustername: test01-dev-es-6.4.2
        master_nodes: 1
        unicast_hosts: 
          - "99.99.99.99:9300"
          - "88.88.88.88:9300"
          - "77.77.77.77:9300"
        master: 
          http_port: 9200
          transport_port: 9300
          jvm_min_heap: 2g
          jvm_max_heap: 2g
          role:
            master: 'true'
            data: 'false'
            ingest: 'true'
        data: 
          http_port: 9201
          transport_port: 9301
          jvm_min_heap: 31g
          jvm_max_heap: 31g
          role:
            master: 'false'
            data: 'true'
            ingest: 'true'
        client: 
          http_port: 9200
          transport_port: 9300
          jvm_min_heap: 4g
          jvm_max_heap: 4g
          role:
            master: 'false'
            data: 'false'
            ingest: 'false'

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
        - "-Dfile.path.lbstatus=/opt/test02a/run/{{ lbstatus_file }}"
        - "-Dlogging.path=/opt/test02a/logs"
        - "-Dnd.hostname={{ salt.grains.get('nodename') }}"
