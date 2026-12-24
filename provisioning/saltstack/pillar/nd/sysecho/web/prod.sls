{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set project = slspath.split('/') | join('-') %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    network: private
    lbstatus_file: {{ lbstatus_file }}
    lb:
      host: lb11.internal.example.org
