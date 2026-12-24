{% set project = slspath.split('/') | join('-') %}
{% set hostname = salt.grains.get('nodename').replace('.internal.example.org','') %}


projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts: 
        - "-Xmx4096m"
        - "-Xms4096m"
        - "-XX:+UseG1GC"
        - "-Dnd.hostname={{ hostname }}"
        - "-Dlogging.path=/opt/{{ project }}/logs"
