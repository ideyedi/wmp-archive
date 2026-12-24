{% set project = slspath.split('/') | join('-') %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    third_party:
      elasticsearch:
        ver: elasticsearch-6.4.2
        clustername: nd.totalsearch
        master_nodes: 2
        unicast_hosts:
          - "172.16.0.101:9300"
          - "172.16.0.102:9300"
          - "172.16.0.103:9300"
        master:
          http_port: 9200
          transport_port: 9300
          jvm_min_heap: 8g
          jvm_max_heap: 8g
          role:
            master: true
            data: false
            ingest: true
        data:
          http_port: 9200
          transport_port: 9300
          jvm_min_heap: 30g
          jvm_max_heap: 30g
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
