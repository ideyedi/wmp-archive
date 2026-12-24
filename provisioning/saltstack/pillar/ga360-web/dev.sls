projects:
  ga360-web:
    user: daemon
    group: daemon
    document_root: /opt/ga360
    robots: off
    ssl: off
    nginx_type: php
    app_list:
      - nginx
      - php-fpm
    domain: 
      - ga360
    ns: internal.example.com
    php_ver: php70
