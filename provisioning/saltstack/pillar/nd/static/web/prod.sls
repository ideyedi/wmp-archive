{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set project = slspath.split('/') | join('-') %}
{% set domain = 'internal.example.com internal.example.com internal.example.com internal.example.com' %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    nginx:
      http:
        server:
          {{ project }}.conf:
            location:
              '~* \.map':
                'allow': '10.0.0.0/16'
                'deny': 'all'

          {{ project }}-ssl.conf:
            location:
              '~* \.map':
                'allow': '10.0.0.0/16'
                'deny': 'all'
