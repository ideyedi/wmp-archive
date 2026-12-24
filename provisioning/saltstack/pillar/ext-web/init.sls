projects:
  ext-web:
    user: daemon
    group: daemon
    source_dir: /opt/ext-web/
    document_root: /opt/ext-web/Public/
    deploy_dir: /opt/deploy/
    deploy_tar: ext-web.tar
    ssl: off
    nginx_type: phalcon
    app_list:
      - nginx
      - php-fpm
      - scribed
      - collectd
      - logstash
    extension_list:
      - phalcon
    domain: 
      - admin-external
    ns: internal.example.com
    php_ver: php7
