projects:
  ext-api:
    user: daemon
    group: daemon
    source_dir: /opt/ext-api/
    document_root: /opt/ext-api/Public/
    deploy_dir: /opt/deploy/
    deploy_tar: ext-api.tar
    ssl: off
    nginx_type: phalcon
    app_list:
      - nginx
      - php-fpm
      - scribed
      - logstash
    extension_list:
      - phalcon
    domain: 
      - api-external
    ns: internal.example.com
    php_ver: php7
    log_path: /opt/ext-api/Storage/Logs/log-*.log
