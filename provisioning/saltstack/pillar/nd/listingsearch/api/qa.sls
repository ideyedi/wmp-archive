{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set project = slspath.split('/') | join('-') %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    pinpoint:
      status: disable
    third_party:
      jennifer:
        version: 5.4.0.5
        host: 10.0.0.31
        port: 1020
