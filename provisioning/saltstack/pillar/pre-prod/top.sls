base:
  '*.pre-prod.*':
    - jenkins
    - tomcat.dev
    - tomcat.pre-prod
    - env.pre-prod
    - elasticsearch

  'web\d+\.pre-prod\.static.wmp':
    - match: pcre
    - static-web.dev

  'api\d+\w.pre-prod.liveinfo.wmp':
    - match: pcre
    - wmp.liveinfo.api.dev
    - wmp.liveinfo.api.pre-prod
    - tomcat.liveinfo

  'web01a.pre-prod.order.wmp':
    - match: pcre
    - gagamel-order-web

  'web01a.pre-prod.biz.wmp':
    - match: pcre
    - gagamel-front-web.dev

  'web01a.pre-prod.admin.wmp':
    - match: pcre
    - gagamel-admin-web.dev

  'sitemanage-api\d+\.pre-prod\.promotion\.wmp':
    - match: pcre
    - promotion-sitemanage.dev
    - promotion-sitemanage.pre-prod

  'member-api\d+\.pre-prod\.promotion\.wmp':
    - match: pcre
    - promotion-member.dev
    - promotion-member.pre-prod

  'deal-except-api\d+\.pre-prod\.promotion\.wmp':
    - match: pcre
    - promotion-deal-except.dev
    - promotion-deal-except.pre-prod

  'api\d+\.pre-prod.deal-coupon\.wmp':
    - match: pcre
    - wslab_deal_coupon_api.pre-prod
    - deal-coupon-api.dev
    - deal-coupon-api.pre-prod
    - deal-coupon-batch.dev
    - deal-coupon-batch.pre-prod

  'external-api\d+\.pre-prod.apigw.example.internal':
    - match: pcre
    - external-gateway.dev
    - external-gateway.pre-prod

  'api\d+\.pre-prod.sitemanage.wmp':
    - match: pcre
    - sitemanage-api.dev
    - sitemanage-api.pre-prod

  'composite-api\d+\.pre-prod.apigw.example.internal':
    - match: pcre
    - composite-api.dev
    - composite-api.pre-prod

  'api\d+\.pre-prod.member.wmp':
    - match: pcre
    - member-api.dev
    - member-api.pre-prod

  'config-api\d+\.pre-prod.apigw.example.internal':
    - match: pcre
    - config-api.dev
    - config-api.pre-prod

  'api\d+\.pre-prod.deal-except\.wmp':
    - match: pcre
    - deal-except
    - deal-except.pre-prod

  'web\d+\.pre-prod.point.wmp':
    - match: pcre
    - point-web.pre-prod

  'web\d+\.stg.campaign.wmp':
    - match: pcre
    - campaign-web

  'cache-api01b.pre-prod.front.internal.example.org':
    - front-cache-api.dev
    - front-cache-proxy

  'cache-batch01b.pre-prod.front.internal.example.org':
    - front-cache-batch.dev
    - front-cache-batch.pre-prod

  'web\d+\.pre-prod\.promotion\.wmp':
    - match: pcre
    - promotion-web.dev
    - promotion-web.pre-prod

  'gw-api\d+\.pre-prod\.promotion\.wmp':
    - match: pcre
    - promotion-gw.dev
    - promotion-gw.pre-prod

  'config-api\d+\.pre-prod\.promotion\.wmp':
    - match: pcre
    - promotion-config.dev
    - promotion-config.pre-prod

  'composite-api\d+\.pre-prod\.promotion\.wmp':
    - match: pcre
    - promotion-composite.dev
    - promotion-composite.pre-prod

## tcrypto-api
  'api\d+[a-z]+\.pre-prod\.tcryptokey.wmp':
    - match: pcre
    - wmp.tcryptokey.api.dev

## POINT
  'gw01a.pre-prod.point.internal.example.org':
    - wmp.point.gw.dev

## wmp-partneralarm-batch
  'batch\d+[a-z]\.pre-prod\.partneralarm\.wmp':
    - match: pcre
    - wmp.partneralarm.batch.dev

## coupon-issuer ( legacy coupon-api )
  'issuer\d+[a-z]\.pre-prod\.coupon\.wmp':
    - match: pcre
    - wmp.coupon.issuer.dev

  'web\d+\.pre-prod\.search-front\.wmp':
    - match: pcre
    - search-front
    - domain_fe_package

  'api\d+\.pre-prod\.review\.wmp*':
    - match: pcre
    - review.dev
    - review.pre-prod

  'api\d+\.pre-prod\.point\.wmp':
    - match: pcre
    - point-api.dev
    - point-api.pre-prod
    - point-batch.dev
    - point-batch.pre-prod

  'deal-api\d+\.pre-prod.seller.wmp':
    - match: pcre
    - seller.deal-api.dev

  'auth-api\d+\.pre-prod.seller.wmp':
    - match: pcre
    - seller.auth-api.dev

## tupload-api
  'api\d+[a-z]+\.pre-prod\.tupload.wmp':
    - match: pcre
    - wmp.tupload.api.dev

  '*.qa.sch.wmp*':
    - datagathering.common
    - datagathering.pre-prod

  'api\d+\.pre-prod\.samsung-pass.wmp':
    - match: pcre
    - wmp.samsungpass.api.dev
    - wmp.samsungpass.api.pre-prod

  'web\d+.pre-prod.mng.wmp':
    - match: pcre
    - gagamel-front-web.dev
    - wmp.mng.web.dev

## session control
## wmp-sessioncontrol-api
  'api\d+\w\.pre-prod\.sessioncontrol.wmp':
    - match: pcre
    - wmp.sessioncontrol.api.dev

  'api01.pre-prod.wpay.internal.example.org':
    - wpay-api.pre-prod
