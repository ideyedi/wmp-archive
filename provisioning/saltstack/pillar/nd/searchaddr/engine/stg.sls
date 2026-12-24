{% set project = slspath.split('/') | join('-') %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    third_party:
      elasticsearch:
        clustername: nd.stg.searchaddr
        master_nodes: 2
        unicast_hosts:
          - "172.16.0.185:9300"
          - "172.16.0.186:9300"
          - "172.16.0.188:9300"
        master:
          http_port: 9200
          transport_port: 9300
          jvm_min_heap: 2g
          jvm_max_heap: 2g
          role:
            master: true
            data: false
            ingest: true
        data:
          http_port: 9201
          transport_port: 9301
          jvm_min_heap: 8g
          jvm_max_heap: 8g
          role:
            master: false
            data: true
            ingest: true
        client:
          http_port: 9200
          transport_port: 9300
          jvm_min_heap: 2g
          jvm_max_heap: 2g
          role:
            master: false
            data: false
            ingest: false
