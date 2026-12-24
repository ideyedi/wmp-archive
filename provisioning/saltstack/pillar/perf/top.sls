base:
  '*.perf.*':
    - match: compound
    - jenkins.perf
    - env.perf
    - tomcat.dev
    - tomcat.prod
    - memcache.prod
    - elasticsearch
    - ldap.nd.dev
    - collectd.perf

## nd-listingsearch-api
  'api\d+[a-z]\.perf\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.api.dev
    - nd.listingsearch.api.perf
    - nd.listingsearch.engine.dev
    - nd.listingsearch.engine.perf

## nd-material-api
  'api\d+[a-z]\.perf\.material\.nd':
    - match: pcre
    - nd.material.api.dev
    - nd.material.api.perf

  'web\d+[a-z]+\.perf\.front.nd':
    - match: pcre
    - nd.front.web.dev
    - nd.front.web.perf

  'web\d+[a-z]\.perf\.msearch\.nd':
    - match: pcre
    - nd.msearch.web.dev
    - nd.msearch.web.perf

  'app\d+[a-z]\.perf\.ext\.nd':
    - match: pcre
    - nd.appext.app.dev
    - nd.appext.app.perf

  'api\d+\w\.perf\.fdeal.nd':
    - match: pcre
    - nd.fdeal.api.dev
    - nd.fdeal.api.prod

  'api\d+\w\.perf\.deal.nd':
    - match: pcre
    - nd.deal.api.dev
    - nd.deal.api.prod

  'api\d+\w\.perf\.assist.nd':
    - match: pcre
    - nd.assist.api.dev
    - nd.assist.api.prod

  'api\d+\w\.perf\.review.nd':
    - match: pcre
    - nd.review.api.dev
    - nd.review.api.prod

  'api\d+\w\.perf\.board.nd':
    - match: pcre
    - nd.board.api.dev
    - nd.board.api.prod

  'api\d+\w\.perf\.prerender.nd':
    - match: pcre
    - nd.prerender.api.dev
    - nd.prerender.api.prod

  'web\d+\w\.perf\.mobile.nd':
    - match: pcre
    - nd.mobile.web.dev
    - nd.mobile.web.prod

  'api\d+\w\.perf\.front.nd':
    - match: pcre
    - nd.front.api.dev
    - nd.front.api.prod

  'api\d+[a-z]\.perf.totalsearch\.nd':
    - match: pcre
    - nd.totalsearch.api.dev
    - nd.totalsearch.api.perf
    - nd.totalsearch.engine.dev
    - nd.totalsearch.engine.prod

  '[sS]1(11[2-9]|30[2-9]|31[0-3])':
    - match: pcre
    - nd.totalsearch.engine.dev
    - nd.totalsearch.engine.prod

  'web\d+[a-z]\.perf\.eventdeal\.wmp':
    - match: pcre
    - wmp.eventdeal.web.dev
    - wmp.eventdeal.web.perf

  'excel\d+[a-z]\.perf\.eventdeal\.wmp':
    - match: pcre
    - wmp.eventdeal.excel.dev
    - wmp.eventdeal.excel.perf

  'app\d+\w\.perf\.front.nd':
    - match: pcre
    - nd.front.app.dev
    - nd.front.api.perf

  'api\d+\w\.perf\.point.nd':
    - match: pcre
    - point-api.dev
    - point-api.perf

  'kibana\d+\w\.perf\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.engine.dev
    - nd.listingsearch.engine.perf

  'web\d+\w\.perf\.epes\.nd':
    - match: pcre
    - nd.epes.web.dev
    - nd.epes.web.perf

  'api\d+\w\.perf\.epes\.nd':
    - match: pcre
    - nd.epes.api.dev
    - nd.epes.api.perf

