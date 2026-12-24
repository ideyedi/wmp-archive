{% set project = slspath.split('/') | join('-') %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    third_party:
      elasticsearch:
        ver: elasticsearch-6.4.2
        clustername: nd.stg.specialsearch
        master_nodes: 2
        unicast_hosts:
          - "172.16.0.172:9300"
          - "172.16.0.173:9300"
          - "172.16.0.174:9300"
        master:
          http_port: 9200
          transport_port: 9300
          jvm_min_heap: 1g
          jvm_max_heap: 1g
          role:
            master: true
            data: false
            ingest: true
        data:
          http_port: 9201
          transport_port: 9301
          jvm_min_heap: 1g
          jvm_max_heap: 1g
          role:
            master: false
            data: true
            ingest: true
        client:
          http_port: 9200
          transport_port: 9300
          jvm_min_heap: 1g
          jvm_max_heap: 1g
          role:
            master: false
            data: false
            ingest: false
