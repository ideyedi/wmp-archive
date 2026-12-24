{% set project      = slspath.split('/') | join('-') %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Dspring.profiles.active=stg"

