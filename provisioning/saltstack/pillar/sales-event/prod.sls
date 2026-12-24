ldap:
  wmp:
    - strategy-dev

projects:
  sales-event:
    user: daemon
    group: daemon
    source_dir: /home/sales-event/
    deploy_dir: /home/deploy/
    deploy_tar: sales-event.tar
    document_root: /home/sales-event/www
    robots: on
    ssl: off
    nginx_type: front
    app_list:
      - nginx
      - php-fpm
{% if 'dev' not in grains['nodename'] %}
      - rsync
{% endif %}
    mon: off
    domain: 
      - sales-event
    ns: internal.example.com
    php_ver: php70
    php_pool: slow
