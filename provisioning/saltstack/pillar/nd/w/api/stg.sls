{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set base_port = 8080 %}
{% set project = slspath.split('/') | join('-') %}
{% set domain = 'internal.example.com internal.example.com internal.example.com internal.example.com' %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    third_party:
      jennifer:
        version: 5.4.0.5
        host: 172.16.0.206
        port: 1020

    nginx:
      http:
        server:
          {{ project }}-ssl.conf:
            location:
              ~ ^/(servicemanager|lbStatusCheck|manager|apiSwaggerUI|apiSwaggerNewUI|apiSwaggerDocs|errorCode|static|v2/api-docs):
                proxy_pass:         'http://localhost:{{ base_port }}'
                proxy_redirect:     'off'
                proxy_http_version: '1.1'
                allow: 10.0.0.0/16
                deny: all
                proxy_set_header:
                  Host:              $host
                  X-Forwarded-For:   $remote_addr
                  X-Forwarded-Proto: $scheme
              = /swagger-ui.html:
                proxy_pass:         'http://localhost:{{ base_port }}'
                proxy_redirect:     'off'
                proxy_http_version: '1.1'
                allow: 10.0.0.0/16
                deny: all
                proxy_set_header:
                  Host:              $host
                  X-Forwarded-For:   $remote_addr
                  X-Forwarded-Proto: $scheme

