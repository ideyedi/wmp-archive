{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set project = slspath.split('/') | join('-') %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:

    conf:
      Service:
        Connector:
          maxHttpHeaderSize: 32
