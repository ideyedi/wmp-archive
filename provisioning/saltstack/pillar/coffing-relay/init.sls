projects:
  coffing-relay:
    user: daemon
    group: daemon
    source_dir: /opt/coffing-relay/
    document_root: /opt/coffing-relay/
    deploy_dir: /opt/deploy/
    deploy_tar: coffing-relay.tar
    ssl: on
    nginx_type: php
    app_list:
      - nginx
      - php-fpm
    extension_list:
      - sap
      - opcache
    domain: 
      - coffing-relay
    ns: internal.example.com
    php_ver: php54
