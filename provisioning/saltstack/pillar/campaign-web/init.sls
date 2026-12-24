projects:
  campaign-web:
    user: daemon
    group: daemon
    source_dir: /home/campaingn-web/
    deploy_dir: /home/deploy/
    deploy_tar: campaign-web.tar
    document_root: /home/campaign-web/www
    robots: on
    ssl: off
    nginx_type: front
    app_list:
      - nginx
      - php-fpm
{% if 'dev' not in grains['nodename'] %}
      - logstash
      - memcached 
      - rsync
{% endif %}
    extension_list:
      - key_mng
      - memcache
      - scisecux
      - cert
    mon: on
    domain: 
      - campaign
    ns: internal.example.com
    php_ver: php70
    php_pool: slow
