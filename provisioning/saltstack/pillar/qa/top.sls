base:
  '*.qa.*':
    - jenkins.qa
    - env.qa
    - tomcat.dev
    - tomcat.qa
    - memcache.qa
    - elasticsearch
    - ldap.nd.qa
    - pinpoint.dev
    - pinpoint.qa
    - filebeat.dev
    - filebeat.qa
    - auditbeat.dev
    - auditbeat.qa

## nd-settle-batch
  'batch\d+\w\.qa\.settle\.nd':
    - match: pcre
    - nd.settle.batch.dev

## nd-servicegw-ext
  'ext\d+\w\.qa\.servicegateway\.nd':
    - match: pcre
    - nd.servicegw.ext.dev

## nd-chatbotcti-api
  'api\d+\w\.qa\.chatbot-cti.nd':
    - match: pcre
    - nd.chatbotcti.api.dev

## nd-vobservatory-indexer
  'indexer\d+\w\.qa\.vobservatory\.nd':
    - match: pcre
    - nd.vobservatory.indexer.dev

## nd-vabtestprocess-batch
  'processbatch\d+\w\.qa\.vabtest\.nd':
    - match: pcre
    - nd.vabtestprocess.batch.dev

## nd-vsearch-web
  'web\d+\w\.qa\.vsearch.nd':
    - match: pcre
    - nd.vsearch.web.dev

## nd-vabtest-processor
  'processor\d+\w\.qa\.vabtest.nd':
    - match: pcre
    - nd.vabtest.processor.dev

## nd-servicegw-batch
  'batch\d+\w\.qa\.servicegateway\.nd':
    - match: pcre
    - nd.servicegw.batch.dev

## nd-vmypage-web
  'web\d+\w\.qa\.vmypage.nd':
    - match: pcre
    - nd.vmypage.web.dev

## nd-vrecommendation-preprocessor
  'preprocessor\d+\w\.qa\.vrecommendation\.nd':
    - match: pcre
    - nd.vrecommendation.preprocessor.dev

## nd-internal-product-search-api
  'api\d+\w\.qa\.internal-product-search.nd':
    - match: pcre
    - nd.internalsearch.api.dev

## nd-vshare-web
  'web\d+\w\.qa\.vshare\.nd':
    - match: pcre
    - nd.vshare.web.dev
 
## wpay-api
  'api01a.qa.wpay.internal.example.org':
    - wpay-api.dev
    - wpay-api.qa

## nd-vemployee-api
  'api\d+\w\.qa\.vemployee\.nd':
    - match: pcre
    - nd.vemployee.api.dev

## nd-vsearch-provider
  'api\d+\w\.qa\.vsearch-provider\.nd':
    - match: pcre
    - nd.vsearch.provider.dev


## nd-vproduct-api
  'api\d+\w\.qa\.vproduct.nd':
    - match: pcre
    - nd.vproduct.api.dev


## nd sticker api
  'api\d+\w\.qa\.sticker\.nd\.':
    - match: pcre
    - nd.sticker.api.dev2

## nd-vobservatory-batch
  'batch\d+\w\.qa\.vobservatory.nd':
    - match: pcre
    - nd.vobservatory.batch.dev


## nd-messageproducer-api
  'api\d+\w\.qa\.message-producer.nd':
    - match: pcre
    - nd.messageproducer.api.dev

## nd-servicegw-pc
  'web\d+\w.qa.servicegateway.nd':
    - match: pcre
    - nd.servicegw.pc.dev

## nd-servicegw-mweb
  'mweb\d+\w.qa.servicegateway.nd':
    - match: pcre
    - nd.servicegw.mweb.dev

## nd-servicegw-app
  'app\d+\w.qa.servicegateway.nd':
    - match: pcre
    - nd.servicegw.app.dev

## nd-servicegw-appext
  'appext\d+\w.qa.servicegateway.nd':
    - match: pcre
    - nd.servicegw.appext.dev

## nd-servicegw-search
  'search\d+\w.qa.servicegateway.nd':
    - match: pcre
    - nd.servicegw.search.dev

## nd-servicegw-msearch
  'msearch\d+\w.qa.servicegateway.nd':
    - match: pcre
    - nd.servicegw.msearch.dev

## nd-vobservatory-processor
  'processor\d+\w\.qa\.vobservatory.nd':
    - match: pcre
    - nd.vobservatory.processor.dev

## nd-vobservatory-preprocessor
  'preprocessor\d+\w\.qa\.vobservatory.nd':
    - match: pcre
    - nd.vobservatory.preprocessor.dev

## nd-vobservatory-api
  'api\d+\w\.qa\.vobservatory.nd':
    - match: pcre
    - nd.vobservatory.api.dev

## nd-vstats-batch
  'batch\d+\w\.qa\.vstats.nd':
    - match: pcre
    - nd.vstats.batch.dev

## nd-vstats-web
  'web\d+\w\.qa\.vstats.nd':
    - match: pcre
    - nd.vstats.web.dev

## nd-vlog-gateway
  'gateway\d+\w\.qa\.vlog.nd':
    - match: pcre
    - nd.vlog.gateway.dev

## nd-gatewayadmin-api
  'api\d+\w\.qa\.gateway-admin.nd':
    - match: pcre
    - nd.gatewayadmin.api.dev

## nd-vweblog-api
  'api\d+\w\.qa\.vweblog.nd':
    - match: pcre
    - nd.vweblog.api.dev

## nd-vreview-api
  'api\d+\w\.qa\.vreview.nd':
    - match: pcre
    - nd.vreview.api.dev

## nd-vclaim-batch
  'batch\d+\w\.qa\.vclaim.nd':
    - match: pcre
    - nd.vclaim.batch.dev

## nd-vclaim-consumer
  'consumer\d+\w\.qa\.vclaim.nd':
    - match: pcre
    - nd.vclaim.consumer.dev

## nd-vclaim-api
  'api\d+\w\.qa\.vclaim.nd':
    - match: pcre
    - nd.vclaim.api.dev

## nd-listing-api
  'api\d+\w\.qa\.listing.nd':
    - match: pcre
    - wmp.listing.api.dev

## nd-vbenefit-batch
  'batch\d+\w\.qa\.vbenefit.nd':
    - match: pcre
    - nd.vbenefit.batch.dev

## nd-tconfig-api
  'api\d+\w\.qa\.tconfig.nd':
    - match: pcre
    - nd.tconfig.api.dev

## nd-vbenefit-api
  'api\d+\w\.qa\.vbenefit.nd':
    - match: pcre
    - nd.vbenefit.api.dev

## nd-vbenefit-web
  'web\d+\w\.qa\.vbenefit.nd':
    - match: pcre
    - nd.vbenefit.web.dev

## nd-paymentsettlegw-api
  'api\d+\w\.qa\.paymentsettlegw.nd':
    - match: pcre
    - nd.paymentsettlegw.api.dev

## nd-displayhistory-api
  'api\d+\w\.qa\.displayhistory.nd':
    - match: pcre
    - nd.displayhistory.api.dev

## nd-analytics-gateway
  'api\d+\w\.qa\.analyticsgw.nd':
    - match: pcre
    - nd.analytics.gateway.dev

## nd-vuser-api
  'api\d+\w\.qa\.vuser.nd':
    - match: pcre
    - nd.vuser.api.dev

## nd-front-web
  'web01+\w\.qa\.front.nd':
    - match: pcre
    - nd.front.web.dev
    - nd.front.web.qa

## nd-front-webtemp
  'web02+\w\.qa\.front.nd':
    - match: pcre
    - nd.front.webtemp.dev

## nd-mobile-web
  'web01+\w\.qa\.mobile.nd':
    - match: pcre
    - nd.mobile.web.dev
    - nd.mobile.web.qa

## nd-mobile-webtemp
  'web02+\w\.qa\.mobile.nd':
    - match: pcre
    - nd.mobile.webtemp.dev

## nd-vorder-batch
  'batch\d+\w\.qa\.vorder.nd':
    - match: pcre
    - nd.vorder.batch.dev

## nd-vmessage-web
  'web\d+\w\.qa\.vmessage.nd':
    - match: pcre
    - nd.vmessage.web.dev

## nd-vabtest-web
  'web\d+\w\.qa\.vabtest.nd':
    - match: pcre
    - nd.vabtest.web.dev
    - nd.vabtest.web.jdk11

## nd-wtalk-consumer
  'consumer\d+\w\.qa\.wtalk.nd':
    - match: pcre
    - nd.wtalk.consumer.qa

## nd-vmessage-api
  'api\d+\w\.qa\.vmessage.nd':
    - match: pcre
    - nd.vmessage.api.dev

## nd-vmessage-batch
  'batch\d+\w\.qa\.vmessage.nd':
    - match: pcre
    - nd.vmessage.batch.dev

## nd-vindexer-batch
  'indexer\d+.qa\.vsearch.nd':
    - match: pcre
    - nd.vindexer.batch.dev
    - nd.vindexercatalog.batch.dev
    - nd.vdictionary.batch.dev
    - nd.vkeywordindexer.batch.dev
    - nd.vkeyword.batch.dev
    - nd.vindexerpreprocessor.batch.dev

## nd-vsearch-api
  'api\d+\w\.qa\.vsearch.nd':
    - match: pcre
    - nd.vsearch.api.dev

## nd-vmessage-consumer 
  'consumer\d+\w\.qa\.vmessage.nd':
    - match: pcre
    - nd.vmessage.consumer.dev

## nd-display-api
  'api\d+\w\.qa\.display.nd':
    - match: pcre
    - nd.display.api.dev

## nd-vcrawling-batch
  'batch\d+\w\.qa\.vcrawling.nd':
    - match: pcre
    - nd.vcrawling.batch.dev

## nd-visionaidata-api
  'data-api\d+\w\.qa\.visionaiservice.nd':
    - match: pcre
    - nd.visionaidata.api.dev

## nd-vorder-web
  'web\d+\w\.qa\.vorder.nd':
    - match: pcre
    - nd.vorder.web.dev

## nd-wpush-api
  'api\d+\w\.qa\.wpush.nd':
    - match: pcre
    - nd.wpush.api.dev

## nd-producthistory-api
  'api\d+\w\.qa\.product-history.nd':
    - match: pcre
    - nd.producthistory.api.dev

## nd-vshipping-api
  'api\d+\w\.qa\.vshipping.nd':
    - match: pcre
    - nd.vshipping.api.dev

## nd-vorder-api
  'api\d+\w\.qa\.vorder.nd':
    - match: pcre
    - nd.vorder.api.dev

## nd-vseller-web
  'web\d+\w\.qa\.vseller.nd':
    - match: pcre
    - nd.vseller.web.dev

## nd-vboa-web
  'web\d+\w\.qa\.vboa.nd':
    - match: pcre
    - nd.vboa.web.dev

## nd-adminpayplace-web
  'web\d+\w\.qa\.admin.pg':
    - match: pcre
    - pg.adminpayplace.web.dev

## nd-partnerpayplace-web
  'web\d+\w\.qa\.partner.pg':
    - match: pcre
    - pg.partnerpayplace.web.dev

## nd-vboa-api
  'api\d+\w\.qa\.vboa.nd':
    - match: pcre
    - nd.vboa.api.dev

## nd-vseller-api
  'api\d+\w\.qa\.vseller.nd':
    - match: pcre
    - nd.vseller.api.dev

## nd-vcontent-batch
  'batch\d+\w\.qa\.vcontent.nd':
    - match: pcre
    - nd.vcontent.batch.dev
    - nd.vweblog.batch.dev

## nd-vmypage-api
  'api\d+\w\.qa\.vmypage.nd':
    - match: pcre
    - nd.vmypage.apitemp.dev

## nd-v-gateway
  'gateway\d+\w\.qa\.v.nd':
    - match: pcre
    - nd.v.gateway.dev

## nd-vapi-gateway
  'gateway\d+\w\.qa\.vapi.nd':
    - match: pcre
    - nd.vapi.gateway.dev

## nd-vfront-api
  'api\d+\w\.qa\.vfront.nd':
    - match: pcre
    - nd.vfront.api.dev

## nd-vcontent-api
  'api\d+\w\.qa\.vcontent.nd':
    - match: pcre
    - nd.vcontent.api.dev

## nd-vcms-api
  'api\d+\w\.qa\.vcms.nd':
    - match: pcre
    - nd.vcms.api.dev

## nd-vcms-web
  'web\d+\w\.qa\.vcms.nd':
    - match: pcre
    - nd.vcms.web.dev

## nd-vfront-web
  'web\d+\w\.qa\.vfront.nd':
    - match: pcre
    - nd.vfront.web.dev

## nd-vapp-api
  'api\d+\w\.qa\.vapp.nd':
    - match: pcre
    - nd.vapp.api.dev

## nd-relay-api
  'api\d+\w\.qa\.relay.nd':
    - match: pcre
    - nd.relay.api.appjar

## nd-specialprice-api
  'api\d+\w\.qa\.specialprice.nd':
    - match: pcre
    - nd.specialprice.api.dev

## nd-wmember-api
  'api\d+\w\.qa\.wmember.nd':
    - match: pcre
    - nd.wmember.api.dev

## nd-wbenefit-api
  'api\d+\w\.qa\.wbenefit.nd':
    - match: pcre
    - nd.wbenefit.api.dev

## nd-wbenefitcalculator-app
  'calculator\d+\w\.qa\.wbenefit.nd':
    - match: pcre
    - nd.wbenefit.calculator.dev

## nd-twating-web
  'web\d+\w\.qa\.twaiting.nd':
    - match: pcre
    - nd.twaiting.web.dev

## nd-pointsaving-api
  'api\d+\w\.qa\.pointsaving.nd':
    - match: pcre
    - nd.pointsaving.api.dev
    - nd.pointsaving.api.qa

## wmp-wmars-api
  'api\d+[a-z]\.qa\.wmars\.wmp':
    - match: pcre
    - wmp.wmars.api.dev

## nd-promotioncomper-api
  'api\d+\w\.qa\.promotioncomper.nd':
    - match: pcre
    - nd.promotioncomper.api.dev

## nd-promotionentry-api
  'api\d+\w\.qa\.promotionentry.nd':
    - match: pcre
    - nd.promotionentry.api.dev

## nd-mart-api
  'api\d+\w\.qa\.mart.nd':
    - match: pcre
    - nd.mart.api.dev

## nd-lwuser-api
  'api\d+\w\.qa\.lwuser.nd':
    - match: pcre
    - nd.lwuser.api.dev

## nd-logrecord-api
  'kafka\d+\w\.qa\.logrecord.nd':
    - match: pcre
    - nd.logrecord.api.dev

##nd-couponsearch
  'app\d+\w\.qa\.couponupdate\.nd\.':
    - match: pcre
    - nd.couponupdate.batch.dev

  'app\d+\w\.qa\.coupontarget\.nd\.':
    - match: pcre
    - nd.coupontarget.batch.dev

##nd-ticketflexible-api
  'api\d+\w\.qa\.ticketflexible.nd':
    - match: pcre
    - nd.ticketflexible.api.dev

##nd-ticketservice-api
  'api\d+\w\.qa\.ticketservice.nd':
    - match: pcre
    - nd.ticketservice.api.dev

## nd-wsupport-api
  'api\d+\w\.qa\.wsupport.nd':
    - match: pcre
    - nd.wsupport.api.dev

## nd-settlesupport-api
  'api\d+\w\.qa\.settlesupport.nd':
    - match: pcre
    - nd.settlesupport.api.dev

## nd-settlesupport-batch
  'batch\d+\w\.qa\.settlesupport.nd':
    - match: pcre
    - nd.settlesupport.batch.dev

##nd-ticketdelivery-gw
  'gateway\d+\w\.qa\.ticketdelivery.nd':
    - match: pcre
    - nd.ticketdelivery.gw.dev
    #- nd.ticketdelivery.gw.qa

##nd-ticketservice-config
  'config\d+\w\.qa\.ticketservice.nd':
    - match: pcre
    - nd.ticketservice.config.dev
    #- nd.ticketservice.config.qa

##nd-ticketinternal-api
  'api\d+\w\.qa\.ticketinternal.nd':
    - match: pcre
    - nd.ticketinternal.api.dev
    #- nd.ticketinternal.api.qa

##nd-ticketexternal-api
  'api\d+\w\.qa\.ticketexternal.nd':
    - match: pcre
    - nd.ticketexternal.api.dev
    #- nd.ticketexternal.api.qa

##nd-ticketmessage-api
  'api\d+\w\.qa\.ticketmessage.nd':
    - match: pcre
    - nd.ticketmessage.api.dev
    #- nd.ticketmessage.api.qa

##nd-ticketbatch-api
  'api\d+\w\.qa\.ticketbatch.nd':
    - match: pcre
    - nd.ticketbatch.api.dev
    #- nd.ticketbatch.api.qa

##wmp-tvendor-api
  'api\d+\w\.qa\.tvendor.wmp':
    - match: pcre
    - wmp.tvendor.api.dev

##nd-ocrjudge-api
  'api\d+\w\.qa.ocrjudge.nd':
    - match: pcre
    - nd.ocrjudge.api.dev

##nd-ocrinspect-api
  'api\d+\w\.qa.ocrinspect.nd':
    - match: pcre
    - nd.ocrinspect.api.dev

##nd-ocrinspect-batch
  'batch\d+\w.qa.ocrinspect.nd':
    - match: pcre
    - nd.ocrinspect.batch.dev

##nd-frontpartner-api
  'api\d+\w\.qa\.frontpartner.nd':
    - match: pcre
    - nd.frontpartner.api.dev

## nd-paymentalarm-api
  'api\d+\w\.qa\.paymentalarm.nd':
    - match: pcre
    - nd.paymentalarm.api.dev

## liveorderlist
  'api\d+\w\.qa\.liveorderlist\.nd':
    - match: pcre
    - nd.liveorderlist.api.dev

## orderlistcomposite
  'api\d+\w\.qa\.orderlistcomposite\.nd':
    - match: pcre
    - nd.orderlistcomposite.api.dev

## nd-backoffice-gateway
  'gateway\d+\w\.qa\.backoffice\.nd':
    - match: pcre
    - nd.backoffice.gateway.dev

## nd-internal-gateway
  'gateway\d+\w\.qa\.internal\.nd':
    - match: pcre
    - nd.internal.gateway.dev

## t-img
  'api01a\.qa\.tupload.wmp':
    - match: pcre
    - wmp.tupload.web.dev

### culture
  'web\d+[a-z]\.qa\.taffiliate\.wmp':
    - match: pcre
    - wmp.taffiliate.web.dev

  'web\d+[a-z]\.qa\.ticket\.wmp':
    - match: pcre
    - wmp.ticket.web.dev
    - wmp.ticket.web.qa

  'web\d+[a-z]\.qa\.mticket\.wmp':
    - match: pcre
    - wmp.mticket.web.dev
    - wmp.mticket.web.qa

  'api\d+[a-z]\.qa\.ticket\.wmp':
    - match: pcre
    - wmp.ticket.api.dev
    - wmp.ticket.api.qa

  'batch\d+[a-z]\.qa\.ticket\.wmp':
    - match: pcre
    - wmp.ticket.batch.dev
    - wmp.ticket.batch.qa

  'web\d+[a-z]\.qa\.onestop\.wmp':
    - match: pcre
    - wmp.onestop.web.dev
    - wmp.onestop.web.qa

  'app\d+[a-z]\.qa\.onestop\.wmp':
    - match: pcre
    - wmp.onestop.app.dev
    - wmp.onestop.app.qa

  'api\d+[a-z]\.qa\.onestop\.wmp':
    - match: pcre
    - wmp.onestop.api.dev
    - wmp.onestop.api.qa

  'web\d+[a-z]\.qa\.tadmin\.wmp':
    - match: pcre
    - wmp.tadmin.web.dev
    - wmp.tadmin.web.qa

  'web\d+[a-z]\.qa\.tpartner\.wmp':
    - match: pcre
    - wmp.tpartner.web.dev
    - wmp.tpartner.web.qa

  'nas\d+[a-z]\.qa\.eventdeal\.wmp':
    - match: pcre
    - wmp.eventdeal.nas.dev

  'api\d+[a-z]\.qa\.epes\.nd':
    - match: pcre
    - nd.epes.api.dev

  'web\d+[a-z]\.qa\.epes\.nd':
    - match: pcre
    - nd.epes.web.dev

## tupload-api
  'api\d+[a-z]+\.qa\.tupload.wmp':
    - match: pcre
    - wmp.tupload.api.dev

## tcrypto-api
  'api\d+[a-z]+\.qa\.tcryptokey.wmp':
    - match: pcre
    - wmp.tcryptokey.api.dev

## nd-listingsearch-api
  'api\d+[a-z]\.qa\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.api.dev
    - nd.listingsearch.api.qa
    - nd.listingsearch.engine.dev
    - nd.listingsearch.engine.qa

## nd-listingsearch-engine
  'engine\d+[a-z]\.qa\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.engine.dev
    - nd.listingsearch.engine.qa

## nd-listingsearch-index
  'index\d+[a-z]\.qa\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.engine.dev
    - nd.listingsearch.engine.qa
    - wmp.fashion.indexer.dev
    - wmp.fashion.indexercmswsin.dev
    - nd.catalog.batch.dev
    - nd.search.batch.dev

## nd-listingsearch-batch
  'batch\d+\w\.qa\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.engine.dev
    - nd.listingsearch.engine.qa

## wmp-eventdeal-web
  'web\d+[a-z]\.qa\.eventdeal\.wmp':
    - match: pcre
    - wmp.eventdeal.web.dev

## wmp-eventdeal-excel
  'excel\d+[a-z]\.qa\.eventdeal\.wmp':
    - match: pcre
    - wmp.eventdeal.excel.dev

## wpay-yellow-api
  'api\d+[a-z]\.qa\.yellow\.wpay':
    - match: pcre
    - wpay.yellow.api.dev

## wpay-yellow-redis
  'redis\d+[a-z]\.qa\.yellow\.wpay':
    - match: pcre
    - wpay.yellow.redis.dev

## nd-totalsearch-api
  'api\d+[a-z]\.qa\.totalsearch\.nd':
    - match: pcre
    - nd.totalsearch.api.dev
    - nd.totalsearch.api.qa
    - nd.totalsearch.engine.dev
    - nd.totalsearch.engine.qa

## nd-totalsearch-engine
  'engine\d+[a-z]\.qa\.totalsearch\.nd':
    - match: pcre
    - nd.totalsearch.engine.dev
    - nd.totalsearch.engine.qa

## nd-totalsearch-index
  'index\d+[a-z]\.qa\.totalsearch\.nd':
    - match: pcre
    - nd.totalsearch.engine.dev
    - nd.totalsearch.engine.qa

## wildlfy test
  'ubuntu01\.qa\.net\.sysadmin':
    - match: pcre
    - wmp.search.api.dev

## nd-mypage-api
  'api\d+[a-z]\.qa\.mypage\.nd':
    - match: pcre
    - nd.mypage.api.dev

## nd-searchaddr-api
  'api\d+[a-z]\.qa\.searchaddr\.nd':
    - match: pcre
    - nd.searchaddr.api.dev
    - nd.searchaddr.api.qa

## nd-msearch-web
  'web01+[a-z]\.qa\.msearch\.nd':
    - match: pcre
    - nd.msearch.web.dev
    - nd.msearch.web.qa

## nd-msearch-webtemp
  'web02+[a-z]\.qa\.msearch\.nd':
    - match: pcre
    - nd.msearch.webtemp.dev

## nd-search-web
  'web01+[a-z]\.qa\.search\.nd':
    - match: pcre
    - nd.search.web.dev

## nd-search-webtemp
  'web02+[a-z]\.qa\.search\.nd':
    - match: pcre
    - nd.search.webtemp.dev

## wmp-svcsettle-web
  'web\d+[a-z]\.qa\.svcsettle\.wmp':
    - match: pcre
    - wmp.svcsettle.web.dev
    - wmp.svcsettle.web.qa

## wmp-svcsettle-batch
  'batch\d+[a-z]\.qa\.svcsettle\.wmp':
    - match: pcre
    - wmp.svcsettle.batch.dev

## wmp-svcsettle-api
  'api\d+[a-z]\.qa\.svcsettle\.wmp':
    - match: pcre
    - wmp.svcsettle.api.dev
    - wmp.svcsettle.api.qa

## nd-specialsearch-api
  'api\d+[a-z]\.qa\.specialsearch\.nd':
    - match: pcre
    - nd.specialsearch.api.dev
    - nd.specialsearch.api.qa
    - tomcat.8570

  'api\d+[a-z]\.qa\.sdg\.wmp':
    - match: pcre
    - wmp.sdg.api.dev

########################################################
# wmp ad system 

  'gateway01a\.qa\.adsearch\.wmp':
    - match: pcre
    - ad.search.gw.dev
    - ad.internal.api.dev

  'api01a\.qa\.adsearch\.wmp':
    - match: pcre
    - ad.search.api.dev

  'api01a\.qa\.adcenter\.wmp':
    - match: pcre
    - ad.api.dev

  'web01a\.qa\.ad\.wmp':
    - match: pcre
    - ad.web.dev

## batch
  'job\d+[a-z]\.qa\.batch.nd':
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
    - nd.searchaddr.engine.qa
    - nd.benefit.batch.dev
    - nd.wdisplay.batch.dev
    - nd.internalsearch.batch.dev
    - nd.delivery.batch.dev


## nd-product-batch
  'batch\d+\w\.qa.product.nd':
    - match: pcre
    - nd.product.batch.qa

## nd-wmember-batch
  'batch\d+\w\.qa.wmember.nd':
    - match: pcre
    - nd.wmember.batch.dev

## nd-extservice-api
  'api\d+[a-z]\.qa\.extservice\.nd':
    - match: pcre
    - nd.extservice.api.dev
    - nd.extservice.api.qa

## nd-benefit-api
  'api\d+[a-z]\.qa\.benefit\.nd':
    - match: pcre
    - nd.benefit.api.dev
    - nd.benefit.api.qa

## nd-material-api
  'api\d+[a-z]\.qa\.material\.nd':
    - match: pcre
    - nd.material.api.dev

## nd-app-api
  'api\d+[a-z]\.qa\.app\.nd':
    - match: pcre
    - nd.app.api.dev
    - nd.app.api.qa

## nd-edge-api
  'api\d+[a-z]\.qa\.edge\.nd':
    - match: pcre
    - nd.edge.api.dev
    - nd.edge.api.qa

##nd-exauth-api-qa
  'api\d+[a-z]\.qa\.exauth\.nd':
    - match: pcre
    - nd.exauth.api.dev
    - nd.exauth.api.qa

## jenkins
  'jenkins.internal.example.org':
    - jenkins.deploy.dev

## point api
  'api01a.qa.point.internal.example.org':
    - point-api.dev
    - point-api.qa
    - point-batch.dev
    - point-batch.stg

# new point-api
  'api\d+\w\.qa\.point\.nd':
    - match: pcre
    - nd.point.api.dev

# new point-job
  'job\d+\w\.qa\.point\.nd':
    - match: pcre
    - nd.point.job.dev


  'gw01a.qa.point.internal.example.org':
    - wmp.point.gw.dev

## culture gateway
  'gw\d+[a-z]\.qa\.culture.nd':
    - match: pcre
    - nd.culture.gw.dev
    - nd.culture.gw.qa

  'api01a.qa.outsettle.internal.example.org':
    - nd.outsettle.api.dev
    - nd.outsettle.api.qa

  'web\d+[a-z]\.qa\.waffiliate.nd':
    - match: pcre
    - nd.waffiliate.web.dev
    - nd.waffiliate.web.qa

  'api01a.qa.search.internal.example.org':
    - nd.search.api.dev
    - nd.search.api.qa

  'api\d+[a-z]\.qa\.facebook.nd':
    - match: pcre
    - nd.facebook.api.dev
    - nd.facebook.api.qa

  'api\d+[a-z]\.qa.gw.nd':
    - match: pcre
    - nd.gw.api.dev
    - nd.gw.api.qa

## batch
  'batch01a.qa.payment.internal.example.org':
    - nd.payment.batch.dev

## pqm qa
  'web02a.qa.admin.internal.example.org':
    - match: pcre
    - nd.admin.web.dev

  'web02a.qa.escrow.internal.example.org':
    - match: pcre
    - nd.escrow.web.dev

  'web02a.qa.escrow-mobile.internal.example.org':
    - match: pcre
    - nd.escrowmobile.web.dev

  'web02a.qa.partner.internal.example.org':
    - match: pcre
    - nd.partner.web.dev

  'api01a.qa.paydoc.internal.example.org':
    - nd.paydoc.api.dev
    - nd.paydoc.api.qa

  'batch\d+[a-z]\.qa\.datasync\.nd\.':
    - match: pcre
    - nd.datasync.batch.dev

  'api01a.qa.prerender.internal.example.org':
    - nd.prerender.api.dev

  'web01a.qa.admin.internal.example.org':
    - match: pcre
    - nd.admin.web.dev
    - nd.admin.web.qa

  'web03a.qa.admin.internal.example.org':
    - match: pcre
    - nd.admin.web.dev
    - nd.admin.web.qa

  'web01a.qa.escrow.internal.example.org':
    - match: pcre
    - nd.escrow.web.dev
    - nd.escrow.web.qa

  'web01a.qa.escrow-mobile.internal.example.org':
    - match: pcre
    - nd.escrowmobile.web.dev
    - nd.escrowmobile.web.qa

  'app01+[a-z]\.qa\.front\.nd':
    - match: pcre
    - nd.front.app.dev
    - nd.front.app.qa

## nd-front-apptemp
  'app02+[a-z]\.qa\.front\.nd':
    - match: pcre
    - nd.front.apptemp.dev

## nd-appext-api
  'app01+[a-z]\.qa\.ext\.nd':
    - match: pcre
    - nd.appext.app.dev
    - nd.appext.app.qa

## nd-appexttemp-api
  'app02+[a-z]\.qa\.ext\.nd':
    - match: pcre
    - nd.appext.apptemp.dev

  'api01a.qa.wms.internal.example.org':
    - match: pcre
    - nd.wms.api.dev
    - nd.wms.api.qa

  'api01a.qa.dealsearch.internal.example.org':
    - match: pcre
    - nd.dealsearch.api.dev

  'web01a.qa.partner.internal.example.org':
    - match: pcre
    - nd.partner.web.dev
    - nd.partner.web.qa

  'web\d+[a-z].qa.rms.internal.example.org':
    - match: pcre
    - nd.rms.web.dev
    - nd.rms.web.qa

  'web01a.qa.static.internal.example.org':
    - match: pcre
    - nd.static.web.dev

  'web01a.qa.shortcut.internal.example.org':
    - match: pcre
    - nd.shortcut.web.dev2

  'api01a.qa.shortcut.internal.example.org':
    - match: pcre
    - nd.shortcut.api.dev
    - nd.shortcut.api.qa

  'api\d+\w\.qa\.user\.nd':
    - match: pcre
    - nd.user.api.dev

  'api01a.qa.assist.internal.example.org':
    - match: pcre
    - nd.assist.api.dev
    - nd.assist.api.qa

  'api01a.qa.deal.internal.example.org':
    - match: pcre
    - nd.deal.api.appjar
    - nd.deal.api.qa2

  'api01a.qa.fdeal.internal.example.org':
    - match: pcre
    - nd.fdeal.api.dev

  'api01a.qa.front.internal.example.org':
    - match: pcre
    - nd.front.api.dev

  'api01a.qa.escrow.internal.example.org':
    - match: pcre
    - nd.escrow.api.dev
    - nd.escrow.api.qa

  'api\d+\w\.qa\.escrowadmin\.nd':
    - match: pcre
    - nd.escrowadmin.api.dev
    - nd.escrowadmin.api.qa

  'api\d+[a-z]\.qa\.escrowext\.nd':
    - match: pcre
    - nd.escrowext.api.dev
    - nd.escrowext.api.qa

  'api01a.qa.payment.internal.example.org':
    - match: pcre
    - nd.payment.api.dev
    - nd.payment.api.qa

  'api01a.qa.shipping.internal.example.org':
    - match: pcre
    - nd.shipping.api.dev
    - nd.shipping.api.qa

  'api01a.qa.delivery.internal.example.org':
    - match: pcre
    - nd.delivery.api.dev

  'api01a.qa.admin.internal.example.org':
    - match: pcre
    - nd.admin.api.dev
    - nd.admin.api.qa

  'api01a.qa.partner.internal.example.org':
    - match: pcre
    - nd.partner.api.dev

   # nd-upload-api
  'api((?!01a)\d+\w)\.qa\.upload\.nd':
    - match: pcre
    - nd.upload.api.appjar
 
  'api01a.qa.upload.internal.example.org':
    - match: pcre
    - nd.upload.api.dev
    - nd.upload.api.qa
    - nd.view.web.dev

  'api01a.qa.review.internal.example.org':
    - match: pcre
    - nd.review.api.dev
    - nd.review.api.qa

  'api01a.qa.board.internal.example.org':
    - match: pcre
    - nd.board.api.dev
    - nd.board.api.qa

  'api01a.qa.authority.internal.example.org':
    - match: pcre
    - nd.authority.api.dev
    - nd.authority.api.qa

  'api01a.qa.promotion.internal.example.org':
    - match: pcre
    - nd.promotion.api.dev

  'api01a.qa.settle.internal.example.org':
    - match: pcre
    - nd.settle.api.dev
    - nd.settle.api.qa

  'api01a.qa.cryptokey.internal.example.org':
    - match: pcre
    - nd.cryptokey.api.dev
    - nd.cryptokey.api.qa

  'api01a.qa.mail.internal.example.org':
    - match: pcre
    - nd.mail.api.dev
    - nd.mail.api.qa

  'api01a.qa.message.internal.example.org':
    - match: pcre
    - nd.message.api.dev
    - nd.message.api.qa

  'api01a.qa.config.internal.example.org':
    - match: pcre
    - nd.config.api.dev
    - nd.config.api.qa

  'api01a.qa.sap.internal.example.org':
    - match: pcre
    - nd.sap.api.dev
    - nd.sap.api.qa

  'api01a.qa.coupon.internal.example.org':
    - match: pcre
    - nd.coupon.api.dev
    - nd.coupon.api.qa
    - tomcat.8570

  'api01a.qa.w.internal.example.org':
    - match: pcre
    - nd.w.api.dev
    - nd.w.api.qa

  'batch01a.qa.deal.internal.example.org':
    - match: pcre
    - nd.deal.batch.dev

  'batch01a.qa.rms.internal.example.org':
    - match: pcre
    - nd.rms.batch.dev

  'batch01a.qa.escrow.internal.example.org':
    - match: pcre
    - nd.escrow.batch.dev

  'batch01a.qa.shipping.internal.example.org':
    - match: pcre
    - nd.shipping.batch.dev

  'batch\d+\w.qa.categorysearch.nd':
    - match: pcre
    - nd.categorysearch.batch.dev

## nd-aml
  'app01a.qa.aml.internal.example.org':
    - nd.aml.dev

## da-clickConsumer-batch
  'consumer\d+\w\.qa\.daclick\.nd':
    - match: pcre
    - ad.daclickConsumer.batch.dev

## da-viewConsumer-batch
  'consumer\d+\w\.qa\.daview\.nd':
    - match: pcre
    - ad.daviewConsumer.batch.dev

## ad-log-collector
  'collector01a.qa.adlog.internal.example.org':
    - match: pcre
    - ad.log.collector.dev

## nd-benefit-coupon-batch
  'app\d+\w.qa.benefitcouponbatch.nd':
    - match: pcre
    - nd.benefitcoupon.batch.dev
