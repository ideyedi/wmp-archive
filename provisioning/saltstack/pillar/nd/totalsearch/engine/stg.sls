{% set project = slspath.split('/') | join('-') %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    third_party:
      elasticsearch:
        ver: elasticsearch-6.4.2
        clustername: nd.stg.totalsearch
        master_nodes: 2
        unicast_hosts:
          - "172.16.0.199:9300"
          - "172.16.0.201:9300"
          - "172.16.0.202:9300"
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
          jvm_min_heap: 4g
          jvm_max_heap: 4g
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
