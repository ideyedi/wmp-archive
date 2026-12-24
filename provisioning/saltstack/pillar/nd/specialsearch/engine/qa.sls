{% set project = slspath.split('/') | join('-') %}                                                                                     

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    third_party:
      elasticsearch:
        clustername: nd.qa.specialsearch
        unicast_hosts:
          - "10.0.0.11:9300"
        master:
          jvm_min_heap: 4g
          jvm_max_heap: 4g
        client:
          jvm_min_heap: 1g
          jvm_max_heap: 1g
