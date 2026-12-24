{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set base_port = 8080 %}
{% set project = slspath.split('/') | join('-') %}
{% set domain = 'internal.example.com internal.example.com internal.example.com internal.example.com *.internal.example.com' %}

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
              root:        /upload/external/
              return: 307 https://$host$request_uri
            hard_conf: >
                if ( $request_method !~ ^(GET|HEAD|POST|PUT|DELETE)$ ) { return 405; }
            include:
              conf/gzip.conf:    yes
              conf/status.conf:  yes

          {{ project }}-ssl.conf:
            basic:
              listen:      '*:443'
              server_name: 127.0.0.1 localhost {{ domain }}
              access_log:  /var/log/nginx/{{ project }}-ssl/access.log main
              error_log:   /var/log/nginx/{{ project }}-ssl/error.log  notice
              root:        /upload/external/
            hard_conf: >
                if ( $request_method !~ ^(GET|HEAD|POST|PUT|DELETE)$ ) { return 405; }
            include:
              'conf/gzip.conf':    yes
              'conf/status.conf':  yes
              'conf/ssl.conf':     yes
            location:
              /:
                try_files: $uri =404
                add_header: Content-Disposition "attachment; filename='$arg_filename'"
