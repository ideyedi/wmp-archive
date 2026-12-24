projects:
  ## This is the KEY to get this pillar data from state argument
  promotion-proxy-deal-except:
    user: daemon
    group: daemon
    ssl: off
    nginx_type: proxy
    app_list:
      - nginx
    domain: 
      - promotion-deal-except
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
        - '^~ /deal/exception/coupon/group'
        - '^~ /deal/exception/group'
      cache_key: '$scheme$request_method$host$request_uri$request_body'
      cache_time: 3m
      cache_method: POST
