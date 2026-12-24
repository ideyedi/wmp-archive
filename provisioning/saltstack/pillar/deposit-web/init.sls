ldap:
  wmp:
    - live-improve

projects:
  deposit-web:  
    user: daemon
    group: daemon
    source_dir: /home/settle/www/
    document_root: /home/settle/www/
    deploy_dir: /home/deploy/
    deploy_tar: deposit-web.tar
    robots: off
    ssl: off
    nginx_type: legacy
    app_list:
      - nginx
      - php-fpm
{% if 'dev' not in grains['nodename'] %}
      - collectd
{% endif %}
    extension_list:
      - key_mng
    domain: 
      - settle
    ns: internal.example.com
    php_ver: php54
