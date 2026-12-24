{% set project      = slspath.split('/') | join('-') %}


projects:
  {{ project }}:
    java:
        home: /usr/lib/jvm/java-11-openjdk
