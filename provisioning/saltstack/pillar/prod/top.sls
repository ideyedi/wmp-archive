base:
  'not *.dev.* and not *.qa.* and not *.stg.* and not *.pre-prod.* and not *.perf.* and not *.system.*':
    - match: compound
    - jenkins
    - env.prod
    - tomcat.dev
    - tomcat.prod
    - memcache.prod
    - elasticsearch
    - ldap.nd.prod
    - pinpoint.dev
    - pinpoint.prod
    - filebeat.dev
    - filebeat.prod
    - auditbeat.dev
    - auditbeat.prod


## nd-settle-batch
  'batch\d+\w\.settle\.nd':
    - match: pcre
    - nd.settle.batch.dev
    - nd.settle.batch.prod

## nd-servicegw-ext
  'ext\d+\w\.servicegateway\.nd':
    - match: pcre
    - nd.servicegw.ext.dev
    - nd.servicegw.ext.prod

## nd-vobservatory-indexer
  'indexer\d+\w\.vobservatory\.nd':
    - match: pcre
    - nd.vobservatory.indexer.dev
    - nd.vobservatory.indexer.prod

## nd-vabtestprocess-batch
  'processbatch\d+\w\.vabtest\.nd':
    - match: pcre
    - nd.vabtestprocess.batch.dev

## nd-servicegw-batch
  'batch\d+\w\.servicegateway\.nd':
    - match: pcre
    - nd.servicegw.batch.dev
    - nd.servicegw.batch.prod

## nd-vsearch-provider
  'api\d+\w\.vsearch-provider.nd':
    - match: pcre
    - nd.vsearch.provider.dev
    - nd.vsearch.provider.prod


## nd-chatbotcti-api
  'api\d+\w\.chatbot-cti.nd':
    - match: pcre
    - nd.chatbotcti.api.dev
    - nd.chatbotcti.api.prod


## nd-messageproducer-api
  'api\d+\w\.message-producer.nd':
    - match: pcre
    - nd.messageproducer.api.dev
    - nd.messageproducer.api.prod

## nd-vabtest-processor
  'processor\d+\w\.vabtest.nd':
    - match: pcre
    - nd.vabtest.processor.dev
    - nd.vabtest.processor.prod

## nd-internal-product-search-api
  'api\d+\w\.internal-product-search.nd':
    - match: pcre
    - nd.internalsearch.api.dev
    - nd.internalsearch.api.prod

## nd-vindexerpreprocessor-batch
  'batch\d+\w\.vindexer-preprocessor.nd':
    - match: pcre
    - nd.vindexerpreprocessor.batch.dev

## nd-vsearch-web
  'web\d+\w\.vsearch.nd':
    - match: pcre
    - nd.vsearch.web.dev
    - nd.vsearch.web.prod

## nd-vmypage-web
  'web\d+\w\.vmypage.nd':
    - match: pcre
    - nd.vmypage.web.dev
    - nd.vmypage.web.prod

## nd-branchlog-batch
  'branchlog\d+\w\.batch.nd':
    - match: pcre
    - nd.branchlog.batch.dev
    - nd.branchlog.batch.prod

## nd-vrecommendation-preprocessor
  'preprocessor\d+\w\.vrecommendation\.nd':
    - match: pcre
    - nd.vrecommendation.preprocessor.dev
    - nd.vrecommendation.preprocessor.prod

## nd-vshare-web
  'web\d+\w\.vshare\.nd':
    - match: pcre
    - nd.vshare.web.dev
    - nd.vshare.web.prod
 
## nd-vemployee-api
  'api\d+\w\.vemployee\.nd':
    - match: pcre
    - nd.vemployee.api.dev
    - nd.vemployee.api.prod

## nd-vproduct-api
  'api\d+\w\.vproduct.nd':
    - match: pcre
    - nd.vproduct.api.dev
    - nd.vproduct.api.prod

## nd-vobservatory-batch
  'batch\d+\w\.vobservatory.nd':
    - match: pcre
    - nd.vobservatory.batch.dev

## nd sticker api
  'api([0][1-9]|10)c\.sticker\.nd':
    - match: pcre
    - nd.sticker.api.dev
    - nd.sticker.api.prod
    - tomcat.9037

## nd sticker api-embedded
  'api((?!10)[1-2][0-9])[b-c]\.sticker\.nd':
    - match: pcre
    - nd.sticker.api.dev2
    - nd.sticker.api.prod2


## nd-servicegw-app
  'app\d+\w\.servicegateway.nd':
    - match: pcre
    - nd.servicegw.app.dev
    - nd.servicegw.app.prod


## nd-servicegw-web
  'web\d+\w\.servicegateway.nd':
    - match: pcre
    - nd.servicegw.pc.dev
    - nd.servicegw.pc.prod


## nd-servicegw-mweb
  'mweb\d+\w\.servicegateway.nd':
    - match: pcre
    - nd.servicegw.mweb.dev
    - nd.servicegw.mweb.prod

## nd-servicegw-msearch
  'msearch\d+\w\.servicegateway.nd':
    - match: pcre
    - nd.servicegw.msearch.dev
    - nd.servicegw.msearch.prod

## nd-servicegw-search
  'search\d+\w\.servicegateway.nd':
    - match: pcre
    - nd.servicegw.search.dev
    - nd.servicegw.search.prod

## nd-servicegw-appext
  'appext\d+\w\.servicegateway.nd':
    - match: pcre
    - nd.servicegw.appext.dev
    - nd.servicegw.appext.prod


## nd-vobservatory-processor
  'processor\d+\w\.vobservatory.nd':
    - match: pcre
    - nd.vobservatory.processor.dev
    - nd.vobservatory.processor.prod

## nd-vobservatory-preprocessor
  'preprocessor\d+\w\.vobservatory.nd':
    - match: pcre
    - nd.vobservatory.preprocessor.dev
    - nd.vobservatory.preprocessor.prod

## nd-vobservatory-api
  'api\d+\w\.vobservatory.nd':
    - match: pcre
    - nd.vobservatory.api.dev
    - nd.vobservatory.api.prod

## nd-vetl-api
  'api\d+\w\.vetl.nd':
    - match: pcre
    - nd.vetl.api.dev
    - nd.vetl.api.prod


## nd-vstats-batch
  'batch\d+\w\.vstats.nd':
    - match: pcre
    - nd.vstats.batch.dev

## nd-vstats-web
  'web\d+\w\.vstats.nd':
    - match: pcre
    - nd.vstats.web.dev
    - nd.vstats.web.prod

## nd-vbenefit-batch
  'batch\d+\w\.vbenefit.nd':
    - match: pcre
    - nd.vbenefit.batch.dev

## nd-gatewayadmin-api
  'api\d+\w\.gateway-admin.nd':
    - match: pcre
    - nd.gatewayadmin.api.dev
    - nd.gatewayadmin.api.prod

## nd-vlog-gateway
  'gateway\d+\w\.vlog.nd':
    - match: pcre
    - nd.vlog.gateway.dev
    - nd.vlog.gateway.prod

## nd-mydata-api
  'api\d+\w\.mydata':
    - match: pcre
    - nd.mydata.api.dev
    - nd.mydata.api.prod

## nd-listing-api
  'api\d+\w\.listing.nd':
    - match: pcre
    - wmp.listing.api.dev
    - wmp.listing.api.prod

## nd-listing-quality-api
  'api\d+\w\.quality.listing.nd':
    - match: pcre
    - wmp.listing.api.dev
    - wmp.listing.api.quality

## nd-vweblog-api
  'api\d+\w\.vweblog.nd':
    - match: pcre
    - nd.vweblog.api.dev
    - nd.vweblog.api.prod

## nd-vclaim-batch
  'batch\d+\w\.vclaim.nd':
    - match: pcre
    - nd.vclaim.batch.dev
    - nd.vclaim.batch.prod

## nd-vclaim-consumer
  'consumer\d+\w\.vclaim.nd':
    - match: pcre
    - nd.vclaim.consumer.dev
    - nd.vclaim.consumer.prod

## nd-vclaim-api
  'api\d+\w\.vclaim.nd':
    - match: pcre
    - nd.vclaim.api.dev
    - nd.vclaim.api.prod

## nd-vreview-api
  'api\d+\w\.vreview.nd':
    - match: pcre
    - nd.vreview.api.dev
    - nd.vreview.api.prod

## nd-vbenefit-web
  'web\d+\w\.vbenefit.nd':
    - match: pcre
    - nd.vbenefit.web.dev
    - nd.vbenefit.web.prod

## nd-vbenefit-api
  'api\d+\w\.vbenefit.nd':
    - match: pcre
    - nd.vbenefit.api.dev
    - nd.vbenefit.api.prod

## nd-tconfig-api
  'api\d+\w\.tconfig.nd':
    - match: pcre
    - nd.tconfig.api.dev
    - nd.tconfig.api.prod

## nd-paymentsettlegw-api
  'api\d+\w\.paymentsettlegw.nd':
    - match: pcre
    - nd.paymentsettlegw.api.dev
    - nd.paymentsettlegw.api.prod

## nd-displayhistory-api
  'api\d+\w\.displayhistory.nd':
    - match: pcre
    - nd.displayhistory.api.dev
    - nd.displayhistory.api.prod

## group-recruit-admin
  'recruitadminlive.wonders.work':
    - match: pcre
    - group.recruit.admin.dev
    - group.recruit.admin.prod

## group-recruit-front
  'recruitfrontlive.wonders.work':
    - match: pcre
    - group.recruit.front.dev
    - group.recruit.front.prod

## group-recruit-api
  'recruitapilive.wonders.work':
    - match: pcre
    - group.recruit.api.dev
    - group.recruit.api.prod

## group-recruit-batch
  'recruitbatchlive.wonders.work':
    - match: pcre
    - group.recruit.batch.dev
    - group.recruit.batch.prod

## nd-analytics-gateway
  'api\d+\w\.analyticsgw.nd':
    - match: pcre
    - nd.analytics.gateway.dev
    - nd.analytics.gateway.prod

## nd-vuser-api
  'api\d+\w\.vuser.nd':
    - match: pcre
    - nd.vuser.api.dev
    - nd.vuser.api.prod

## nd-vorder-batch
  'batch\d+\w\.vorder.nd':
    - match: pcre
    - nd.vorder.batch.dev

## nd-vmessage-web
  'web\d+\w\.vmessage.nd':
    - match: pcre
    - nd.vmessage.web.dev
    - nd.vmessage.web.prod

## nd-wtalk-consumer
  'consumer\d+\w\.wtalk.nd':
    - match: pcre
    - nd.wtalk.consumer.prod

## nd-vabtest-web
  'web\d+\w\.vabtest.nd':
    - match: pcre
    - nd.vabtest.web.dev
    - nd.vabtest.web.prod

## nd-vmessage-api
  'api\d+\w\.vmessage.nd':
    - match: pcre
    - nd.vmessage.api.dev
    - nd.vmessage.api.prod

## nd-producthistory-api
  'api\d+\w\.product-history.nd':
    - match: pcre
    - nd.producthistory.api.dev
    - nd.producthistory.api.prod

## nd-vmessage-batch
  'batch\d+\w\.vmessage.nd':
    - match: pcre
    - nd.vmessage.batch.dev

## nd-vindexer-batch
  'indexer\d+\w\.vsearch.nd':
    - match: pcre
    - nd.vindexer.batch.dev
    - nd.vkeywordindexer.batch.dev
    - nd.vkeyword.batch.dev

## nd-vindexercatalog-batch
  'indexer\d+\w\.vsearch-catalog.nd':
    - match: pcre
    - nd.vindexercatalog.batch.dev
    - nd.vdictionary.batch.dev

## nd-vmessage-consumer 
  'consumer\d+\w\.vmessage.nd':
    - match: pcre
    - nd.vmessage.consumer.dev

## nd-display-api
  'api\d+\w\.display.nd':
    - match: pcre
    - nd.display.api.dev
    - nd.display.api.prod

## nd-vorder-web
  'web\d+\w\.vorder.nd':
    - match: pcre
    - nd.vorder.web.dev
    - nd.vorder.web.prod

## nd-vorder-api
  'api\d+\w\.vorder.nd':
    - match: pcre
    - nd.vorder.api.dev
    - nd.vorder.api.prod

## nd-vsearch-api
  'api\d+\w\.vsearch.nd':
    - match: pcre
    - nd.vsearch.api.dev
    - nd.vsearch.api.prod

## nd-visionaidata-api
  'w-data-api\d+\w\.visionaiservice.nd':
    - match: pcre
    - nd.visionaidata.api.dev
    - nd.visionaidata.api.prod

## nd-vcrawling-batch
  'batch\d+\w\.vcrawling.nd':
    - match: pcre
    - nd.vcrawling.batch.dev
    - nd.vcrawling.batch.prod

## nd-partnerpayplace-web
  'web\d+\w\.partner.pg':
    - match: pcre
    - pg.partnerpayplace.web.dev
    - pg.partnerpayplace.web.prod

## nd-wpush-api
  'api\d+\w\.wpush.nd':
    - match: pcre
    - nd.wpush.api.dev
    - nd.wpush.api.prod

## nd-vshipping-api
  'api\d+\w\.vshipping.nd':
    - match: pcre
    - nd.vshipping.api.dev
    - nd.vshipping.api.prod


## nd-vboa-web
  'web\d+\w\.vboa.nd':
    - match: pcre
    - nd.vboa.web.dev
    - nd.vboa.web.prod

## nd-vfront-web
  'web\d+\w\.vfront.nd':
    - match: pcre
    - nd.vfront.web.dev
    - nd.vfront.web.prod

## nd-vboa-api
  'api\d+\w\.vboa.nd':
    - match: pcre
    - nd.vboa.api.dev
    - nd.vboa.api.prod

## nd-vcontent-batch
  'batch\d+\w\.vcontent.nd':
    - match: pcre
    - nd.vcontent.batch.dev
    - nd.vweblog.batch.dev

## wmp-listing-indexer
  'batch02.esautocomplete.nd':
    - match: pcre
    - wmp.listing.indexer.dev

## nd-vmypage-api
  'api\d+\w\.vmypage.nd':
    - match: pcre
    - nd.vmypage.apitemp.dev
    - nd.vmypage.apitemp.prod

## nd-relay-api
  'api\d+\w\.relay.nd':
    - match: pcre
    - nd.relay.api.dev
    - nd.relay.api.prod

## nd-v-gateway
  'gateway\d+\w\.v.nd':
    - match: pcre
    - nd.v.gateway.dev
    - nd.v.gateway.prod

## nd-vapi-gateway
  'gateway\d+\w\.vapi.nd':
    - match: pcre
    - nd.vapi.gateway.dev
    - nd.vapi.gateway.prod

## nd-vfront-api
  'api\d+\w\.vfront.nd':
    - match: pcre
    - nd.vfront.api.dev
    - nd.vfront.api.prod

## nd-vcontent-api
  'api\d+\w\.vcontent.nd':
    - match: pcre
    - nd.vcontent.api.dev
    - nd.vcontent.api.prod

## nd-vcms-api
  'api\d+\w\.vcms.nd':
    - match: pcre
    - nd.vcms.api.dev
    - nd.vcms.api.prod


## nd-vseller-api
  'api\d+\w\.vseller.nd':
    - match: pcre
    - nd.vseller.api.dev
    - nd.vseller.api.prod

## nd-vseller-web
  'web\d+\w\.vseller.nd':
    - match: pcre
    - nd.vseller.web.dev
    - nd.vseller.web.prod

## nd-vcms-web
  'web\d+\w\.vcms.nd':
    - match: pcre
    - nd.vcms.web.dev
    - nd.vcms.web.prod

## nd-vapp-api
  'api\d+\w\.vapp.nd':
    - match: pcre
    - nd.vapp.api.dev
    - nd.vapp.api.prod

## nd-specialprice-api
  'api\d+\w\.specialprice.nd':
    - match: pcre
    - nd.specialprice.api.dev
    - nd.specialprice.api.prod

## nd-wmember-api
  'api\d+\w\.wmember.nd':
    - match: pcre
    - nd.wmember.api.dev
    - nd.wmember.api.prod

## nd-wbenefit-api
  'api\d+\w\.wbenefit.nd':
    - match: pcre
    - nd.wbenefit.api.dev
    - nd.wbenefit.api.prod

## nd-wbenefitcalculator-app
  'calculator\d+\w\.wbenefit.nd':
    - match: pcre
    - nd.wbenefit.calculator.dev
    - nd.wbenefit.calculator.prod

## SYS-6089 by john.kang
  '.+\.ad.internal.example.org':
    - match: pcre
    - tomcat.ad

## liveorder
  'api\d+\w\.liveorderlist.nd':
    - match: pcre
    - nd.liveorderlist.api.dev
    - nd.liveorderlist.api.prod

## orderlistcomposite
  'api\d+\w\.orderlistcomposite.nd':
    - match: pcre
    - nd.orderlistcomposite.api.dev
    - nd.orderlistcomposite.api.prod

## nd-mart-api
  'api\d+\w\.mart.nd':
    - match: pcre
    - nd.mart.api.dev
    - nd.mart.api.prod

## nd-lwuser-api
  'api\d+\w\.lwuser.nd':
    - match: pcre
    - nd.lwuser.api.dev
    - nd.lwuser.api.prod

## nd-globalwms-web
  'web\d+\w\.globalwms.nd':
    - match: pcre
    - nd.globalwms.web.dev
    - nd.globalwms.web.prod

##nd-couponsearch
  'app\d+\w\.coupontarget\.nd\.':
    - match: pcre
    - nd.coupontarget.batch.dev

  'app\d+\w\.couponupdate\.nd\.':
    - match: pcre
    - nd.couponupdate.batch.dev


##nd-ticketflexible-api
  'api\d+\w\.ticketflexible.nd':
    - match: pcre
    - nd.ticketflexible.api.dev
    - nd.ticketflexible.api.prod

##nd-ticketservice-api
  'api\d+\w\.ticketservice.nd':
    - match: pcre
    - nd.ticketservice.api.dev
    - nd.ticketservice.api.prod

## nd-wsupport-api
  'api\d+\w\.wsupport.nd':
    - match: pcre
    - nd.wsupport.api.dev
    - nd.wsupport.api.prod

## nd-settlesupport-api
  'api\d+\w\.settlesupport.nd':
    - match: pcre
    - nd.settlesupport.api.dev
    - nd.settlesupport.api.prod

## nd-settlesupport-batch
  'batch\d+\w\.settlesupport.nd':
    - match: pcre
    - nd.settlesupport.batch.dev

##nd-ticketdelivery-gw
  'gateway\d+\w\.ticketdelivery.nd':
    - match: pcre
    - nd.ticketdelivery.gw.dev
    - nd.ticketdelivery.gw.prod

##nd-ticketservice-config
  'config\d+\w\.ticketservice.nd':
    - match: pcre
    - nd.ticketservice.config.dev
    - nd.ticketservice.config.prod

##nd-ticketinternal-api
  'api\d+\w\.ticketinternal.nd':
    - match: pcre
    - nd.ticketinternal.api.dev
    - nd.ticketinternal.api.prod

##nd-ticketexternal-api
  'api\d+\w\.ticketexternal.nd':
    - match: pcre
    - nd.ticketexternal.api.dev
    - nd.ticketexternal.api.prod

##nd-ticketmessage-api
  'api\d+\w\.ticketmessage.nd':
    - match: pcre
    - nd.ticketmessage.api.dev
    - nd.ticketmessage.api.prod

##nd-ticketbatch-api
  'api\d+\w\.ticketbatch.nd':
    - match: pcre
    - nd.ticketbatch.api.dev
    - nd.ticketbatch.api.prod

##wmp-tvendor-api
  'api\d+\w\.tvendor.wmp':
    - match: pcre
    - wmp.tvendor.api.dev
    - wmp.tvendor.api.prod

##wmp-tourcoupon-batch
  'batch\d+\w\.tourcoupon\.nd':
    - match: pcre
    - wmp.tourcoupon.batch.dev
    - wmp.tourcoupon.batch.prod

##nd-ocrjudge-api
  'api\d+\w\.ocrjudge.nd':
    - match: pcre
    - nd.ocrjudge.api.dev
    - nd.ocrjudge.api.prod

##nd-ocrinspect-api
  'api\d+\w\.ocrinspect.nd':
    - match: pcre
    - nd.ocrinspect.api.dev
    - nd.ocrinspect.api.prod

##nd-ocrinspect-batch
  'batch\d+\w.ocrinspect.nd':
    - match: pcre
    - nd.ocrinspect.batch.dev

##nd-frontpartner-api
# 기존 인스턴스가 남아있어 정규식으로 분리
  'api((?!01|02|03|04)\d+)c\.frontpartner.nd':
    - match: pcre
    - nd.frontpartner.api.dev
    - nd.frontpartner.api.prod

## nd-paymentalarm-api
  'api\d+\w\.paymentalarm.nd':
    - match: pcre
    - nd.paymentalarm.api.dev
    - nd.paymentalarm.api.prod

## wmp-sessioncontrol-api
  'api\d+\w\.sessioncontrol.wmp':
    - match: pcre
    - wmp.sessioncontrol.api.dev
    - wmp.sessioncontrol.api.prod

## nd-greendeploy-app
  'app\d+\w\.greendeploy.nd':
    - match: pcre
    - nd.greendeploy.app.dev
    - nd.greendeploy.app.prod

## nd-spass-api
  'api\d+\w\.spass.nd':
    - match: pcre
    - nd.spass.api.dev
    - nd.spass.api.prod

  'web\d+\w\.epes\.nd':
    - match: pcre
    - nd.epes.web.dev
    - nd.epes.web.prod

  'api\d+\w\.epes\.nd':
    - match: pcre
    - nd.epes.api.dev
    - nd.epes.api.prod

## nd-backoffice-gateway
  'gateway\d+\w\.backoffice\.nd':
    - match: pcre
    - nd.backoffice.gateway.dev
    - nd.backoffice.gateway.prod

## nd-internal-gateway
  'gateway\d+\w\.internal\.nd':
    - match: pcre
    - nd.internal.gateway.dev
    - nd.internal.gateway.prod

## nd-listingsearch-api
  'api\d+\w\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.api.dev
    - nd.listingsearch.api.prod
    - nd.listingsearch.engine.dev
    - nd.listingsearch.engine.prod

## nd-listingsearch-engine
  'engine\d+\w\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.engine.dev
    - nd.listingsearch.engine.prod

## nd-listingsearch-index
  'index\d+\w\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.engine.dev
    - nd.listingsearch.engine.prod
    - wmp.fashion.indexer.dev

## nd-listingsearch-kibana
  'kibana\d+\w\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.engine.dev
    - nd.listingsearch.engine.prod

## nd-listingsearch-batch
  'batch\d+\w\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.engine.dev
    - nd.listingsearch.engine.prod
    - nd.specialsearch.engine.dev
    - nd.specialsearch.engine.prod

## nd-testsearch-api
  'api\d+\w\.testsearch\.nd':
    - match: pcre
    - nd.testsearch.api.dev
    - nd.testsearch.api.prod
    - nd.testsearch.engine.dev
    - nd.testsearch.engine.prod

## nd-testsearch-engine
  'engine\d+\w\.testsearch\.nd':
    - match: pcre
    - nd.testsearch.engine.dev
    - nd.testsearch.engine.prod

## nd-testsearch-index
  'index\d+\w\.testsearch\.nd':
    - match: pcre
    - nd.testsearch.engine.dev
    - nd.testsearch.engine.prod

## nd-testsearch-kibana
  'kibana\d+\w\.testsearch\.nd':
    - match: pcre
    - nd.testsearch.engine.dev
    - nd.testsearch.engine.prod

## nd-testsearch-batch
  'batch\d+\w\.testsearch\.nd':
    - match: pcre
    - nd.testsearch.engine.dev
    - nd.testsearch.engine.prod

  'admin\d+\.pcs\.wmp':
    - match: pcre
    - wmp.pcs.admin.dev
    - wmp.pcs.admin.prod

  'nas\d+[a-z]\.eventdeal\.wmp':
    - match: pcre
    - wmp.eventdeal.nas.dev
    - wmp.eventdeal.nas.prod

## tupload-api
  'api\d+[a-z]+\.tupload.wmp':
    - match: pcre
    - wmp.tupload.api.dev
    - wmp.tupload.api.prod

## tcrypto-api
  'api\d+[a-z]+\.tcryptokey.wmp':
    - match: pcre
    - wmp.tcryptokey.api.dev
    - wmp.tcryptokey.api.prod

## coupon-issuer ( legacy coupon-api )
  'issuer\d+[a-z]\.coupon\.wmp':
    - match: pcre
    - wmp.coupon.issuer.dev
    - wmp.coupon.issuer.prod
    - tomcat.promotion

## wmp-partneralarm-batch
  'batch\d+[a-z]\.partneralarm\.wmp':
    - match: pcre
    - wmp.partneralarm.batch.dev
    - wmp.partneralarm.batch.prod

## wpay-yellow-api
  'api\d+[a-z]\.yellow\.wpay':
    - match: pcre
    - wpay.yellow.api.dev
    - wpay.yellow.api.prod

## wpay-yellow-redis
  'redis\d+[a-z]\.yellow\.wpay':
    - match: pcre
    - wpay.yellow.redis.dev
    - wpay.yellow.redis.prod

## nd-appext-api
  'app\d+[a-z]\.ext\.nd':
    - match: pcre
    - nd.appext.app.dev
    - nd.appext.app.prod

## wmp-rcmdad-api
  'srch-api\d+[a-z]\.rcmdad\.wmp':
    - match: pcre
    - wmp.rcmdad.api.dev
    - wmp.rcmdad.api.prod

## wmp-eventdeal
  'web\d+[a-z]\.eventdeal\.wmp':
    - match: pcre
    - wmp.eventdeal.web.dev
    - wmp.eventdeal.web.prod

  'excel\d+[a-z]\.eventdeal\.wmp':
    - match: pcre
    - wmp.eventdeal.excel.dev
    - wmp.eventdeal.excel.prod

## wmp-svcsettle-api
  'api\d+[a-z]\.svcsettle\.wmp':
    - match: pcre
    - wmp.svcsettle.api.dev
    - wmp.svcsettle.api.prod

## wmp-svcsettle-web
  'web\d+[a-z]\.svcsettle\.wmp':
    - match: pcre
    - wmp.svcsettle.web.dev
    - wmp.svcsettle.web.prod

## wmp-svcsettle-batch
  'batch\d+\.svcsettle\.wmp':
    - match: pcre
    - wmp.svcsettle.batch.dev

## nd-totalsearch-master
  'master\d+\.totalsearch\.nd':
    - match: pcre
    - nd.totalsearch.engine.dev
    - nd.totalsearch.engine.prod

## nd-totalsearch-api
  'api\d+[a-z]\.totalsearch\.nd':
    - match: pcre
    - nd.totalsearch.api.dev
    - nd.totalsearch.api.prod
    - nd.totalsearch.engine.dev
    - nd.totalsearch.engine.prod

## nd-totalsearch-engine
  'engine\d+\.totalsearch\.nd':
    - match: pcre
    - nd.totalsearch.engine.dev
    - nd.totalsearch.engine.prod

## nd-totalsearch-index
  'index\d+\.totalsearch\.nd':
    - match: pcre
    - nd.totalsearch.engine.dev
    - nd.totalsearch.engine.prod

## nd-totalsearch-index
  'index-engine\d+\.totalsearch\.nd':
    - match: pcre
    - nd.totalsearch.engine.dev
    - nd.totalsearch.engine.prod

## nd-totalsearch-index
  'kibana\d+[a-z]\.totalsearch\.nd':
    - match: pcre
    - nd.totalsearch.engine.dev
    - nd.totalsearch.engine.prod

## nd-mypage-api
  'api\d+c\.mypage\.nd':
    - match: pcre
    - nd.mypage.api.dev
    - nd.mypage.api.prod

## nd-searchaddr-api
  'api\d+[a-z]\.searchaddr\.nd':
    - match: pcre
    - nd.searchaddr.api.dev
    - nd.searchaddr.api.prod
    - nd.searchaddr.engine.dev
    - nd.searchaddr.engine.prod

## nd-searchaddr-engine
  'engine\d+[a-z]\.searchaddr\.nd':
    - match: pcre
    - nd.searchaddr.engine.dev
    - nd.searchaddr.engine.prod

## nd-searchaddr-kibana
  'kibana\d+[a-z]\.searchaddr\.nd':
    - match: pcre
    - nd.searchaddr.engine.dev
    - nd.searchaddr.engine.prod

## nd-msearch-web
  'web\d+[a-z]\.msearch\.nd':
    - match: pcre
    - nd.msearch.web.dev
    - nd.msearch.web.prod

## nd-search-web
  'web\d+[a-z]\.search\.nd':
    - match: pcre
    - nd.search.web.dev
    - nd.search.web.prod


## wmp-outsettle-api
  'api\d+\.outsettle\.wmp':
    - match: pcre
    - wmp.outsettle.api.dev
    - wmp.outsettle.api.prod



## outsettle-api
  'api\d+p.outsettle\.wmp':
    - match: pcre
    - wmp.outsettle.api.dev
    - wmp.outsettle.api.prod

## bitbucket
  'stash\d+[a-z].sysadmin':
    - match: pcre
    - git.example.internal

## nd-specialsearch-api
  'api\d+[a-z]\.specialsearch\.nd':
    - match: pcre
    - nd.specialsearch.api.dev
    - nd.specialsearch.api.prod
    - tomcat.8570
    - nd.specialsearch.engine.dev
    - nd.specialsearch.engine.prod

## nd-specialsearch-engine
  'engine\d+\.specialsearch\.nd':
    - match: pcre
    - nd.specialsearch.engine.dev
    - nd.specialsearch.engine.prod

## nd-specialsearch-kibana
  'kibana\d+[a-z]\.specialsearch\.nd':
    - match: pcre
    - nd.specialsearch.engine.dev
    - nd.specialsearch.engine.prod

## wmp-totalsearch-api
  'api\d+.totalsearch.wmp':
    - match: pcre
    - wmp.totalsearch.api.dev

## wmp-ep-batch
  'rss\d+\.stat\.wmp':
    - match: pcre
    - wmp.ep.batch.dev

## nd-extservice-api
  'api\d+[a-z]\.extservice\.nd':
    - match: pcre
    - nd.extservice.api.dev
    - nd.extservice.api.prod

## wmp-sa-web
  'web\d+[a-z]\.sa\.wmp':
    - match: pcre
    - wmp.sa.web.dev
    - wmp.sa.web.prod

## wmp-wmars-api
  'api\d+[a-z]\.wmars\.wmp':
    - match: pcre
    - wmp.wmars.api.dev
    - wmp.wmars.api.prod

## wmp-sdg-api
  'api\d+[a-z]\.sdg\.wmp':
    - match: pcre
    - wmp.sdg.api.dev
    - wmp.sdg.api.prod

## nd-material-api
  'api\d+[a-z]\.material\.nd':
    - match: pcre
    - nd.material.api.dev
    - nd.material.api.prod

## nd-app-api
  'api\d+[a-z]\.app\.nd':
    - match: pcre
    - nd.app.api.dev
    - nd.app.api.prod


## idxapi-asch
  'idxapi\d+\.asch\.wmp':
    - match: pcre
    - wmp.asch.idxapi.dev

## wmp-partner-api
  'api\d+\.partner\.wmp':
    - match: pcre
    - wmp.partner.api.dev

## wmp-liveinfo-api
  'api\d+\.liveinfo\.wmp':
    - match: pcre
    - wmp.liveinfo.api.dev
    - wmp.liveinfo.api.prod
    - tomcat.liveinfo

## wmp-opmonitor-batch
  'batch\d+[a-z]\.opmonitor\.wmp':
    - match: pcre
    - wmp.opmonitor.batch.dev
    - wmp.opmonitor.batch.prod

## hiddenprice.wmp
  'web\d+[a-z]\.hiddenprice\.wmp':
    - match: pcre
    - wmp.hiddenprice.web.dev
    - wmp.hiddenprice.web.prod

## nd-exauth-api
  'api\d+[a-z]\.exauth\.nd':
    - match: pcre
    - nd.exauth.api.dev
    - nd.exauth.api.prod

## nd-edge-api
  'api\d+[a-z]\.edge\.nd':
    - match: pcre
    - nd.edge.api.dev
    - nd.edge.api.prod

## management
  'jennifer01.sys.internal.example.org':
    - jennifer

## search admin
  'admin\d+\w.sch.internal.example.org':
    - match: pcre
    - wmp.sch.admin.dev

## nd search api
  'api\d+\w.search.internal.example.org':
    - match: pcre
    - nd.search.api.dev
    - nd.search.api.prod

## review
  'api01.review.members.internal.example.org':
    - match: pcre
    - members.api.dev

  'api01.review.listing-srch.internal.example.org':
    - listing-search.api.dev
    - listing-search.api.dev-deploy
    - listing-search.indexer.dev-jar
    - listing-search.indexer.dev-script

## batch

  'job\d+\.batch.nd':
    - match: pcre
    - nd.deal.batch.dev
    - nd.escrow.batch.dev
    - nd.facebook.batch.dev
    - nd.dealsearch.batch.dev
    - nd.search.batch.dev
    - nd.searchindexer.batch.dev
    - nd.payment.batch.dev
    - nd.benefit.batch.dev
    - ad.deal.batch.dev
    - wmp.sdg.batch.dev
    - nd.user.batch.dev
    - nd.point.batch.dev
    - nd.review.batch.dev
    - nd.searchaddr.engine.dev
    - nd.searchaddr.engine.prod
    - nd.specialsearch.engine.dev
    - nd.specialsearch.engine.prod
    - nd.wdisplay.batch.dev
    - nd.relay.batch.dev
    - nd.internalsearch.batch.dev
    - nd.delivery.batch.dev

## batch temp
  'job09c.batch.nd':
    - match: pcre
    - nd.deal.batch.dev

## nd-product-batch 
  'batch\d+\.product.nd':
    - match: pcre
    - nd.product.batch.prod

## nd-wmember-batch
  'batch\d+\w\.wmember.nd':
    - match: pcre
    - nd.wmember.batch.dev

# devlivery
  'delivery-api\d+\.nd.wmp':
    - match: pcre
    - nd.delivery.api.dev
    - nd.delivery.api.prod2

## POINT
  'api\d+\.point.wmp':
    - match: pcre
    - point-api.dev
    - point-api.prod
    - point-batch.dev
    - point-batch.pre-prod
    - wmp.point.gw.dev
    - wmp.point.gw.prod

# new point-api
  'api\d+\w\.point\.nd':
    - match: pcre
    - nd.point.api.dev
    - nd.point.api.prod

# new point-job
  'job\d+\w\.point\.nd':
    - match: pcre
    - nd.point.job.dev
    - nd.point.job.prod


## POINT GW
  'gw\d+\w\.point.wmp':
    - match: pcre
    - wmp.point.gw.dev
    - wmp.point.gw.prod

## WONDER

  'api\d+\.paycenter-gw\.wmp':
    - match: pcre
    - paycenter-gw-api.dev
    - paycenter-gw-api.prod


# SALES-EVENT
  'web\d+\.sales-event\.wmp':
    - match: pcre
    - sales-event.prod


###########################################
# ND

  'api\d+[a-z]\.outsettle.nd\.':
    - match: pcre
    - nd.outsettle.api.dev
    - nd.outsettle.api.prod

  'web\d+[a-z]\.waffiliate.nd\.':
    - match: pcre
    - nd.waffiliate.web.dev
    - nd.waffiliate.web.prod

  'api\d+[a-z]\.facebook.nd':
    - match: pcre
    - nd.facebook.api.dev
    - nd.facebook.api.prod

## culture gateway
  'gw\d+[a-z]\.culture.nd':
    - match: pcre
    - nd.culture.gw.dev
    - nd.culture.gw.prod

### culture
  'web\d+\w\.taffiliate\.wmp':
    - match: pcre
    - wmp.taffiliate.web.dev
    - wmp.taffiliate.web.prod

  'web\d+\w\.ticket\.wmp':
    - match: pcre
    - wmp.ticket.web.dev
    - wmp.ticket.web.prod

  'web\d+\w\.mticket\.wmp':
    - match: pcre
    - wmp.mticket.web.dev
    - wmp.mticket.web.prod

  'api\d+\w\.ticket\.wmp':
    - match: pcre
    - wmp.ticket.api.dev
    - wmp.ticket.api.prod

  'batch\d+\w\.ticket\.wmp':
    - match: pcre
    - wmp.ticket.batch.dev
    - wmp.ticket.batch.prod

  'web\d+\w\.onestop\.wmp':
    - match: pcre
    - wmp.onestop.web.dev
    - wmp.onestop.web.prod

  'app\d+\w\.onestop\.wmp':
    - match: pcre
    - wmp.onestop.app.dev
    - wmp.onestop.app.prod

  'api\d+\w\.onestop\.wmp':
    - match: pcre
    - wmp.onestop.api.dev
    - wmp.onestop.api.prod

  'web\d+\w\.tadmin\.wmp':
    - match: pcre
    - wmp.tadmin.web.dev
    - wmp.tadmin.web.prod

  'web\d+\w\.tpartner\.wmp':
    - match: pcre
    - wmp.tpartner.web.dev
    - wmp.tpartner.web.prod

## api gateway
  'api\d+[a-z]\.gw.nd':
    - match: pcre
    - nd.gw.api.dev
    - nd.gw.api.prod



## paydoc api
  'api\d+[a-z].paydoc.internal.example.org':
    - match: pcre
    - nd.paydoc.api.dev
    - nd.paydoc.api.prod

  'web\d+[a-z]+\.zipkin.nd':
    - match: pcre
    - nd.zipkin.web.dev
    - nd.zipkin.web.prod

  'db\d+\.datasync\.nd':
    - match: pcre
    - nd.datasync.batch.dev

  'batch\d+[a-z]+\.deal.nd':
    - match: pcre
    - nd.deal.batch.dev
    - nd.deal.batch.prod

  'batch\d+[a-z]+\.rms.nd':
    - match: pcre
    - nd.rms.batch.dev
    - nd.rms.batch.prod

  'batch\d+[a-z]+\.escrow.nd':
    - match: pcre
    - nd.escrow.batch.dev
    - nd.escrow.batch.prod

  'batch\d+[a-z]+\.shipping.nd':
    - match: pcre
    - nd.shipping.batch.dev
    - nd.shipping.batch.prod

  'batch\d+[a-z]+\.point.nd':
    - match: pcre
    - nd.point.batch.dev
    - nd.point.batch.prod

  'batch\d+[a-z]+\.dealsearch.nd':
    - match: pcre
    - nd.dealsearch.batch.dev
    - nd.dealsearch.batch.prod

  'batch\d+[a-z]+\.payment.nd':
    - match: pcre
    - nd.payment.batch.dev

  'batch\d+[a-z]+\.benefit.nd':
    - match: pcre
    - nd.benefit.batch.dev
    - nd.benefit.batch.prod

  'api\d+[a-z]+\.benefit.nd':
    - match: pcre
    - nd.benefit.api.dev
    - nd.benefit.api.prod

  'api\d+[a-z]+\.wms.nd':
    - match: pcre
    - nd.wms.api.dev
    - nd.wms.api.prod

  'api\d+[a-z]+\.dealsearch.nd':
    - match: pcre
    - nd.dealsearch.api.dev
    - nd.dealsearch.api.prod

  'api\d+[a-z]+\.point.nd':
    - match: pcre
    - nd.point.api.dev
    - nd.point.api.prod

  'web\d+[a-z]+\.escrowmobile.nd':
    - match: pcre
    - nd.escrowmobile.web.dev
    - nd.escrowmobile.web.prod

  'api\d+[a-z]+\.shortcut.nd':
    - match: pcre
    - nd.shortcut.api.dev
    - nd.shortcut.api.prod

## nd-user-api
  'api[234]\d+c\.user.nd':
    - match: pcre
    - nd.user.api.dev
    - nd.user.api.prod

  'api1[56789]c\.user.nd':
    - match: pcre
    - nd.user.api.dev
    - nd.user.api.prod

  'api\d+[a-z]+\.authority.nd':
    - match: pcre
    - nd.authority.api.dev
    - nd.authority.api.prod

## nd-promotion-api
  'api((?!01|02|03)\d+)c\.promotion.nd':
  - match: pcre
  - nd.promotion.api.dev
  - nd.promotion.api.prod

  'api\d+[a-z]+\.payment.nd':
    - match: pcre
    - nd.payment.api.dev
    - nd.payment.api.prod

  'api\d+[a-z]+\.shipping.nd':
    - match: pcre
    - nd.shipping.api.dev
    - nd.shipping.api.prod

  'api\d+[a-z]+\.settle.nd':
    - match: pcre
    - nd.settle.api.dev
    - nd.settle.api.prod

  'api\d+[a-z]+\.cryptokey.nd':
    - match: pcre
    - nd.cryptokey.api.dev
    - nd.cryptokey.api.prod

  'api\d+[a-z]+\.assist.nd':
    - match: pcre
    - nd.assist.api.dev
    - nd.assist.api.prod

  'api(10|11|12|[0][0-9])[b-c].deal.nd':
    - match: pcre
    - nd.deal.api.dev
    - nd.deal.api.prod

  'api((?!10|11|12)[1-3][0-9])[b-c].deal.nd':
    - match: pcre
    - nd.deal.api.appjar
    - nd.deal.api.prod2

  'api\d+[a-z]+\.mail.nd':
    - match: pcre
    - nd.mail.api.dev
    - nd.mail.api.prod

  'api\d+[a-z]+\.message.nd':
    - match: pcre
    - nd.message.api.dev
    - nd.message.api.prod

  'api\d+[a-z]+\.delivery.nd':
    - match: pcre
    - nd.delivery.api.dev
    - nd.delivery.api.prod

## nd-partner-api
  'api((?!01|02)\d+)c\.partner.nd':
    - match: pcre
    - nd.partner.api.dev
    - nd.partner.api.prod

  'api\d+[a-z]+\.admin.nd':
    - match: pcre
    - nd.admin.api.dev
    - nd.admin.api.prod

  'api\d+[a-z]+\.config.nd':
    - match: pcre
    - nd.config.api.dev
    - nd.config.api.prod

  'api\d+[a-z]+\.sap.nd':
    - match: pcre
    - nd.sap.api.dev
    - nd.sap.api.prod

  'api\d+[a-z]+\.prerender.nd':
    - match: pcre
    - nd.prerender.api.dev
    - nd.prerender.api.prod

  'api([2-5][0-9])c\.fdeal\.nd':
    - match: pcre
    - nd.fdeal.api.dev
    - nd.fdeal.api.prod


  'api\d+[a-z]+\.coupon.nd':
    - match: pcre
    - nd.coupon.api.dev
    - nd.coupon.api.prod
    - tomcat.8570

  'api\d+[a-z]+\.w.nd':
    - match: pcre
    - nd.w.api.dev
    - nd.w.api.prod

## nd-upload-api
  'api([234]\d+)\w\.upload.nd':
    - match: pcre
    - nd.upload.api.appjar
    - nd.upload.api.appjarprod

  'api(18|19)\w\.upload.nd':
    - match: pcre
    - nd.upload.api.appjar
    - nd.upload.api.appjarprod

  'api((?!18|19)[01]\d+)\w\.upload.nd':
    - match: pcre
    - nd.upload.api.dev
    - nd.upload.api.prod
    - aws.nd_project.iam.nd-view-fuse
    - collectd.upload

  'api[4567]\d+[a-z]+\.front.nd':
    - match: pcre
    - nd.front.api.dev
    - nd.front.api.prod

  'api\d+[a-z]+\.escrow.nd':
    - match: pcre
    - nd.escrow.api.dev
    - nd.escrow.api.prod

  'api\d+[a-z]+\.escrowadmin.nd':
    - match: pcre
    - nd.escrowadmin.api.dev
    - nd.escrowadmin.api.prod

  'api\d+[a-z]\.escrowext\.nd':
    - match: pcre
    - nd.escrowext.api.dev
    - nd.escrowext.api.prod

  'api\d+[a-z]+\.review.nd':
    - match: pcre
    - nd.review.api.dev
    - nd.review.api.prod

  'api\d+[a-z]+\.board.nd':
    - match: pcre
    - nd.board.api.dev
    - nd.board.api.prod

  'web\d+[a-z]+\.front.nd':
    - match: pcre
    - nd.front.web.dev
    - nd.front.web.prod

  'web\d+[a-z]+\.mobile.nd':
    - match: pcre
    - nd.mobile.web.dev
    - nd.mobile.web.prod

  'web\d+[a-z]+\.admin.nd':
    - match: pcre
    - nd.admin.web.dev
    - nd.admin.web.prod

  'web\d+[a-z]+\.rms.nd':
    - match: pcre
    - nd.rms.web.dev
    - nd.rms.web.prod

  'web\d+[a-z]+\.static.nd':
    - match: pcre
    - nd.static.web.dev
    - nd.static.web.prod

  'web0[12][b-c]\.shortcut.nd':
    - match: pcre
    - nd.shortcut.web.dev
    - nd.shortcut.web.prod

  'web((?!01|02)\d+)\w\.shortcut.nd':
    - match: pcre
    - nd.shortcut.web.dev2
    - nd.shortcut.web.appjarprod


  'web\d+[a-z]+\.view.nd':
    - match: pcre
    - nd.view.web.dev
    - nd.view.web.prod
    - aws.nd_project.iam.nd-view-fuse

  'web\d+[a-z]+\.escrow.nd':
    - match: pcre
    - nd.escrow.web.dev
    - nd.escrow.web.prod

  'app\d+[a-z]+\.escrow.nd':
    - match: pcre
    - nd.escrow.app.dev
    - nd.escrow.app.prod

  'web\d+[a-z]+\.partner.nd':
    - match: pcre
    - nd.partner.web.dev
    - nd.partner.web.prod

  'app\d+[a-z]+\.front\.nd':
    - match: pcre
    - nd.front.app.dev
    - nd.front.app.prod 

  'oms01a.escrow.nd':
    - match: pcre
    - nd.escrow.oms.dev
    - nd.escrow.oms.prod 

  'oms01c.escrow.nd':
    - match: pcre
    - nd.escrow.oms.dev
    - nd.escrow.oms.prod


###########################################
# telmemart

  'web\d+[a-z]*\.front.telemart':
    - match: pcre
    - telemart.front.web.dev
    - telemart.front.web.prod

###########################################
# WMP

  'web\d+\.ga360\.wmp':
    - match: pcre
    - ga360-web.dev

  'api\d+\.listing-srch\.wmp':
    - match: pcre
    - listing-search.api.dev
    - listing-search.api.dev-deploy
    - listing-search.indexer.dev-jar
    - listing-search.indexer.dev-script

  'cache-batch\d+\.front\.wmp':
    - match: pcre
    - front-cache-batch.dev
    - front-cache-batch.prod

  '*personal-info-log.wmp*':
    - personal-info-log

  'api\d+\.review\.wmp*':
    - match: pcre
    - review.dev
    - review.prod
    - tomcat.promotion

  'idx*.sch.wmp*':
    - datagathering.common
    - datagathering.prod

  'zuul01.apigw.example.internal.*':
    - apigw.composite.common
    - apigw.composite.prod

  'eureka01.apigw.example.internal.*':
    - apigw.discovery-server.common
    - apigw.discovery-server.prod

    - apigw.config-server.common
    - apigw.config-server.prod

  'internal-api\d+\.apigw.example.internal':
    - match: pcre
    - internal_gateway

  'internal-api\d+\.auth.wmp':
    - match: pcre
    - rms_authority

  'internal-api\d+\.config.wmp':
    - match: pcre
    - rms_config

  'internal-api\d+\.cert.wmp':
    - match: pcre
    - rms_certification

  'admin\d+\.rms\.wmp':
    - match: pcre
    - rms_web_admin 
    - rms_dummy_web

  'test-web\d+\.rms.wmp':
    - match: pcre
    - rms_dummy_web

  'api\d+\.wpay\.wmp':
    - match: pcre
    - wpay-api

  'api\d+\c.wpay\.wmp':
    - match: pcre
    - wpay-api.prod

  'web\d\d\d\.admin.wmp':
    - match: pcre
    - admin-web

  'admin-api\d\d\.event.wmp':
    - match: pcre
    - event-admin-api

  'test-api\d+\.rms.wmp':
    - match: pcre
    - rms_dummy_api

  'batch\d+\.rms.wmp':
    - match: pcre
    - rms_batch

  'ext-api\d\d\.join\.wmp':
    - match: pcre
    - ext-api

  'ext-web\d\d\.join\.wmp':
    - match: pcre
    - ext-web

  'external-api\d+\.apigw.example.internal':
    - match: pcre
    - external-gateway.dev
    - external-gateway.prod
    - config-api.dev
    - config-api.prod
    - tomcat.ver.8-5-23

  'api\d+\.member.wmp':
    - match: pcre
    - member-api.dev
    - member-api.prod

  'composite-api\d+\.apigw.example.internal':
    - match: pcre
    - composite-api.dev
    - composite-api.prod

  'api\d+\.sitemanage.wmp':
    - match: pcre
    - sitemanage-api.dev
    - sitemanage-api.prod

  'web\d+\.search-front.wmp':
    - match: pcre
    - search-front
    - domain_fe_package

  'web\d+\.search-front-seller.wmp':
    - match: pcre
    - search-front
    - domain_fe_package

  'web\d+\.static.wmp':
    - match: pcre
    - static-web.dev

  'wildfly-test':
    - wf_instance

  'admin\d+\.mgw\.wmp':
    - match: pcre
    - mgw-admin

  'receive-api\d+\.mgw\.wmp':
    - match: pcre
    - mgw-receive-api

  'send-api\d+\.mgw\.wmp':
    - match: pcre
    - mgw-send-api

  'queue\d+\.mgw.wmp':
    - match: pcre
    - rabbitmq

  'api\d+\.tms.wmp':
    - match: pcre
    - tms-api

  'web\d+\.dep.wmp':
    - match: pcre
    - deposit-web

  'web\d+[a-z]\.dep.wmp':
    - match: pcre
    - deposit-web

  'web\d+\.front.wmp':
    - match: pcre
    - gagamel-front-web.prod
    - gagamel-admin-web.prod

  'web\d+\.order.wmp':
    - match: pcre
    - gagamel-order-web

  'api\d+\.members.wmp':
    - match: pcre
    - members.api.dev
    - members.api.prod

  'web\d+\.members.wmp':
    - match: pcre
    - members.web.dev
    - members.web.prod

  'api\d+\.settlement\.wmp':
    - match: pcre
    - tnc-settlement-api
    
  'batch\d+\.settlement\.wmp':
    - match: pcre
    - tnc-settlement-batch

  'web\d+\.settlement\.wmp':
    - match: pcre
    - tnc-settlement-web

  'api\d+\.deal-except\.wmp':
    - match: pcre
    - deal-except

############################################
# coffing

  'relay\d+\.coffing\.wmp':
    - match: pcre
    - coffing-relay


  'relay\d+[a-b]\.coffing\.wmp':
    - match: pcre
    - coffing-relay

#################################
# wlogis TMS

  'web\d+\.wlogis\.wmp':
    - match: pcre
    - wlogis-web 

  'web\d+[a-b]\.wlogis\.wmp':
    - match: pcre
    - wlogis-web 

#################################
# promotion

  'web\d+\.promotion\.wmp':
    - match: pcre
    - promotion-web.dev
    - promotion-web.prod
    - promotion-proxy
    - tomcat.promotion

  'gw-api\d+\.promotion\.wmp':
    - match: pcre
    - promotion-gw.dev
    - promotion-gw.prod
    - promotion-config.dev
    - promotion-config.prod

  'member-api\d+\.promotion\.wmp':
    - match: pcre
    - promotion-member.dev
    - promotion-member.prod

  'composite-api\d+\.promotion\.wmp':
    - match: pcre
    - promotion-composite.dev
    - promotion-composite.prod

  'sitemanage-api\d+\.promotion\.wmp':
    - match: pcre
    - promotion-sitemanage.dev
    - promotion-sitemanage.prod

  'deal-except-api\d+\.promotion\.wmp':
    - match: pcre
    - promotion-deal-except.dev
    - promotion-deal-except.prod
    - promotion-proxy-deal-except

########################################################
# wmp ad system - service zone
#
  'access-api\d+[a-z]\.adcenter\.wmp':
    - match: pcre
    - ad.access.api.dev

  'web\d+\w\.ad\.wmp':
    - match: pcre
    - ad.web.dev
    - ad.web.prod

  'adcenter-api\d+\w\.ad\.wmp':
    - match: pcre
    - ad.api.dev
    - ad.api.prod

  'adcenter-web\d+\w\.ad\.wmp':
    - match: pcre
    - ad.admin.dev
    - ad.admin.prod

  'adcenter\d+[a-z]\.search\.wmp':
    - match: pcre
    - ad.search.gw.dev
    - ad.search.gw.prod
    - ad.internal.api.dev
    - ad.internal.api.prod

  'adcenter-api\d+[a-z]\.search\.wmp':
    - match: pcre
    - ad.search.api.dev
    - ad.search.api.prod

## ad-clickConsumer-batch, da-clickConsumer-batch
  'consumer\d+\w\.click\.nd':
    - match: pcre
    - ad.clickConsumer.batch.dev
    - ad.daclickConsumer.batch.dev
    - ad.daclickConsumer.batch.prod


## ad-viewConsumer-batch, da-viewConsumer-batch
  'consumer\d+\w\.view\.nd':
    - match: pcre
    - ad.viewConsumer.batch.dev
    - ad.daviewConsumer.batch.dev
    - ad.daviewConsumer.batch.prod


########################################################
# wmp front cache 
#
  'cache-api\d[1-4]\.front\.wmp':
    - match: pcre
    - front-cache-api.prod
    - front-cache-proxy
    - tomcat.promotion

  'cache-api\d[5-6]\.front\.wmp':
    - match: pcre
    - front-cache-api.pri-prod
    - front-cache-proxy
    - tomcat.promotion

  'cache-api\d+\w\.front\.nd':
    - match: pcre
    - front-cache-api.new-prod
    - front-cache-proxy
    - tomcat.promotion

  'api\d+\.deal-coupon\.wmp':
    - match: pcre
    - wslab_deal_coupon_api
    - deal-coupon-api.dev
    - deal-coupon-api.prod
    - deal-coupon-batch.dev
    - deal-coupon-batch.prod
    - tomcat.promotion

  'api\d+\.wonder-click\.wmp':
    - match: pcre
    - wonder-click-api
    - wonder-es-client
  
  'data\d+\.wonder-click\.wmp':
    - match: pcre
    - wonder-es-master
    - wonder-es-data

########################################################
# deallist-batch
#
  'deallist05.batch.wmp':
    - match: pcre
    - gagamel-admin-web.prod

  'deallist04.batch.wmp':
    - match: pcre
    - gagamel-admin-web.prod
    - facebook-getter-batch.dev
    - tune.getter.batch.dev
    - tune.log.batch.dev
    - review-push.dev
########################################################
# branchlog01c-batch
#
  'branchlog01c.batch.nd':
    - match: pcre
    - tune.log.batch.dev


########################################################
# samsung-pass
#
  'api\d+\.samsung-pass\.wmp':
    - match: pcre
#    - samsung-pass
    - wmp.samsungpass.api.dev
    - wmp.samsungpass.api.prod

########################################################
# Newbiz
#

  'gw\d+\.newbiz.wmp':
    - match: pcre
    - newbiz-gw

  'ext-api\d+\.member.wmp':
    - match: pcre
    - ext-member-api

  'job\d+[a-c].pointwpay.nd':
    - match: pcre
    - wpay.pointjob.batch.dev
    - wpay.pointjob.batch.prod

#######################################################
# Seller

  'deal-api\d+\.seller.internal.example.org':
    - match: pcre
    - seller.deal-api.dev
    - seller.deal-api.prod

  'auth-api\d+\.seller.internal.example.org':
    - match: pcre
    - seller.auth-api.dev
    - seller.auth-api.prod

## W-MIND
  'api\d+[a-z]*\.logreceiver.nd':
    - match: pcre
    - wmp.logm.kcollector.dev
    - wmp.logm.kcollector.prod

  'job\d+[a-z]*\.batchcluster.nd':
    - match: pcre
    - wmp.logm.kafkatobq.dev

## nd-benefit-coupon-batch
  'app\d+\w.benefitcouponbatch.nd':
    - match: pcre
    - nd.benefitcoupon.batch.dev

########################################################
# PG Settle
# nd-settle-api
#  'api0[1-4]p\.settle.nd':
#    - match: pcre
#    - pg.settle.api.dev
#    - pg.settle.api.prod
#
## nd-sap-api
#  'api\d+p\.sap.nd':
#    - match: pcre
#    - pg.sap.api.dev
#    - pg.sap.api.prod
#
## nd-settlesupport-api
#  'api\d+p\.settlesupport.nd':
#    - match: pcre
#    - pg.settlesupport.api.dev
#    - pg.settlesupport.api.prod
#
## nd-settlesupport-batch
#  'batch\d+p\.settlesupport.nd':
#    - match: pcre
#    - pg.settlesupport.batch.dev
#    - pg.settlesupport.batch.prod
#
#######################################################
# nd-aml
  'app\d+[a-z]*\.aml.nd':
    - match: pcre
    - nd.aml.dev
    - nd.aml.prod
