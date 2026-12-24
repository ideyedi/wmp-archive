projects:
  search-front:
    user: daemon
    group: daemon
    source_dir: /home/search-front/
    deploy_dir: /home/deploy/
    deploy_tar: search-front.tar
    document_root: /home/search-front/
    robots: on
    ssl: on
    nginx_type: codeigniter
    app_list:
      - nginx
      - php-fpm
    extension_list:
      - twig
      - key_mng
    domain: 
      - search
    ns: internal.example.com
    php_ver: php56
