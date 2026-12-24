projects:
  ## This is the KEY to get this pillar data from state argument
  promotion-proxy:
    user: daemon
    group: daemon
    ssl: off
    nginx_type: proxy
    app_list:
      - nginx
    domain: 
      - promotion
    ns: internal.example.com
    nginx:
      opts:
        - 'client_body_buffer_size   1024K;'
        - 'client_header_buffer_size 16k;'
        - 'client_max_body_size      10m;'
        - 'proxy_buffering           on;'
        - 'proxy_buffer_size         1024k;'
        - 'proxy_buffers             1024   1024k;'
        - 'proxy_busy_buffers_size   1024k;'
      cache_rule: 
        - '^~ /promotion/n/body/'
        - '^~ /promotion/g/body/'
      cache_key: '$scheme$request_method$host$request_uri'
      cache_time: 1m                                                                                                                                                                                      
      cache_method: GET
