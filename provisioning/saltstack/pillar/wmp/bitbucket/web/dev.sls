{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set base_port = 7990 %}
{% set project = slspath.split('/') | join('-') %}
{% set domain = 'internal.example.com internal.example.com' %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    nginx:
      http:
        server:
          {{ project }}.conf:
            basic:
              listen:      '*:80'
              server_name: 127.0.0.1 localhost {{ domain }}
              access_log:  /var/log/nginx/{{ project }}/access.log main
              error_log:   /var/log/nginx/{{ project }}/error.log  notice
              root:        /var/www/html
            hard_conf: >
                if ( $request_method !~ ^(GET|HEAD|POST|PUT|DELETE)$ ) { return 405; }
            include:
              conf/gzip.conf:    yes
              conf/status.conf:  yes

            location:
              /:
                try_files: $uri @proxy

              '@proxy':
                proxy_pass:         'http://localhost:{{ base_port }}'
                proxy_redirect:     'off'
                proxy_http_version: '1.1'
                proxy_set_header:
                  Host:              $host
                  X-Forwarded-For:   $remote_addr
                  X-Forwarded-Proto: $scheme

          {{ project }}-ssl.conf:
            basic:
              listen:      '*:443'
              server_name: 127.0.0.1 localhost {{ domain }}
              access_log:  /var/log/nginx/{{ project }}-ssl/access.log main
              error_log:   /var/log/nginx/{{ project }}-ssl/error.log  notice
              root:        /var/html/www
            hard_conf: >
                if ( $request_method !~ ^(GET|HEAD|POST|PUT|DELETE)$ ) {
                    return 405;
                }
            include:
              'conf/gzip.conf':    yes
              'conf/status.conf':  yes
              'conf/ssl.conf':     yes
            location:
              /:
                try_files: $uri @proxy
              '@proxy':
                proxy_pass:         'http://localhost:{{ base_port }}'
                proxy_redirect:     'off'
                proxy_http_version: '1.1'
                proxy_set_header:
                  Host:              $host
                  X-Forwarded-For:   $remote_addr
                  X-Forwarded-Proto: $scheme
