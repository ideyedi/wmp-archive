{% set project = slspath.split('/') | join('-') %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    third_party:
      elasticsearch:
        ver: elasticsearch-6.4.2
        clustername: nd.dev.specialsearch
        master_nodes: 1
        unicast_hosts:
          - "10.0.0.20:9300"
        master:
          http_port: 9200
          transport_port: 9300
          jvm_min_heap: 1g
          jvm_max_heap: 1g
          role:
            master: true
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
      kibana:
        ver: kibana-6.4.2
