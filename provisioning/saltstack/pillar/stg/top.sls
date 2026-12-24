base:
  '*.stg.*':
    - jenkins.stg
    - tomcat.dev
    - tomcat.stg
    - env.stg
    - memcache.stg
    - elasticsearch
    - ldap.nd.stg
    - pinpoint.dev
    - pinpoint.stg
    - filebeat.dev
    - filebeat.stg
    - auditbeat.dev
    - auditbeat.stg

## nd-settle-batch
  'batch\d+\w\.stg\.settle\.nd':
    - match: pcre
    - nd.settle.batch.dev

## nd-servicegw-ext
  'ext\d+\w\.stg\.servicegateway\.nd':
    - match: pcre
    - nd.servicegw.ext.dev

## nd-chatbotcti-api
  'api\d+\w\.stg\.chatbot-cti.nd':
    - match: pcre
    - nd.chatbotcti.api.dev

## nd-vabtestprocess-batch
  'processbatch\d+\w\.stg\.vabtest\.nd':
    - match: pcre
    - nd.vabtestprocess.batch.dev

## nd-vabtest-processor
  'processor\d+\w\.stg\.vabtest.nd':
    - match: pcre
    - nd.vabtest.processor.dev

## nd-servicegw-batch
  'batch\d+\w\.stg\.servicegateway\.nd':
    - match: pcre
    - nd.servicegw.batch.dev

## nd-vmypage-web
  'web\d+\w\.stg\.vmypage.nd':
    - match: pcre
    - nd.vmypage.web.dev

## nd-vrecommendation-preprocessor
  'preprocessor\d+\w\.stg\.vrecommendation\.nd':
    - match: pcre
    - nd.vrecommendation.preprocessor.dev

## nd-message-consumer-api
  'api\d+\w\.stg\.message-consumer.nd':
    - match: pcre
    - nd.messageconsumer.api.dev

## nd-internal-product-search-api
  'api\d+\w\.stg\.internal-product-search.nd':
    - match: pcre
    - nd.internalsearch.api.dev
    - nd.internalsearch.api.stg

## nd-vshare-web
  'web\d+\w\.stg\.vshare\.nd':
    - match: pcre
    - nd.vshare.web.dev
 
## nd-vemployee-api
  'api\d+\w\.stg\.vemployee\.nd':
    - match: pcre
    - nd.vemployee.api.dev

## nd-vproduct-api
  'api\d+\w\.stg\.vproduct.nd':
    - match: pcre
    - nd.vproduct.api.dev

## nd-sticker-api
  'api\d+\w\.stg\.sticker\.nd\.':
    - match: pcre
    - nd.sticker.api.dev2

## nd-vobservatory-batch
  'batch\d+\w\.stg\.vobservatory.nd':
    - match: pcre
    - nd.vobservatory.batch.dev

## nd-messageproducer-api
  'api\d+\w\.stg\.message-producer.nd':
    - match: pcre
    - nd.messageproducer.api.dev

## nd-servicegw-pc
  'web\d+\w.stg.servicegateway.nd':
    - match: pcre
    - nd.servicegw.pc.dev

## nd-servicegw-mweb
  'mweb\d+\w.stg.servicegateway.nd':
    - match: pcre
    - nd.servicegw.mweb.dev

## nd-servicegw-app
  'app\d+\w.stg.servicegateway.nd':
    - match: pcre
    - nd.servicegw.app.dev

## nd-servicegw-appext
  'appext\d+\w.stg.servicegateway.nd':
    - match: pcre
    - nd.servicegw.appext.dev

## nd-servicegw-search
  'search\d+\w.stg.servicegateway.nd':
    - match: pcre
    - nd.servicegw.search.dev

## nd-servicegw-msearch
  'msearch\d+\w.stg.servicegateway.nd':
    - match: pcre
    - nd.servicegw.msearch.dev

## nd-vobservatory-processor
  'processor\d+\w\.stg\.vobservatory.nd':
    - match: pcre
    - nd.vobservatory.processor.dev

## nd-vobservatory-preprocessor
  'preprocessor\d+\w\.stg\.vobservatory.nd':
    - match: pcre
    - nd.vobservatory.preprocessor.dev

## nd-vobservatory-api
  'api\d+\w\.stg\.vobservatory.nd':
    - match: pcre
    - nd.vobservatory.api.dev

## nd-vstats-batch
  'batch\d+\w\.stg\.vstats.nd':
    - match: pcre
    - nd.vstats.batch.dev

## nd-vstats-web
  'web\d+\w\.stg\.vstats.nd':
    - match: pcre
    - nd.vstats.web.dev

## nd-vlog-gateway
  'gateway\d+\w\.stg\.vlog.nd':
    - match: pcre
    - nd.vlog.gateway.dev

## nd-mydata-api
  'api\d+\w\.stg\.mydata':
    - match: pcre
    - nd.mydata.api.dev

## nd-gatewayadmin-api
  'api\d+\w\.stg\.gateway-admin.nd':
    - match: pcre
    - nd.gatewayadmin.api.dev
    - nd.gatewayadmin.api.stg

## nd-listing-api
  'api\d+\w\.stg\.listing.nd':
    - match: pcre
    - wmp.listing.api.dev

## nd-vweblog-api
  'api\d+\w\.stg\.vweblog.nd':
    - match: pcre
    - nd.vweblog.api.dev

## nd-vreview-api
  'api\d+\w\.stg\.vreview.nd':
    - match: pcre
    - nd.vreview.api.dev

## nd-vclaim-batch
  'batch\d+\w\.stg\.vclaim.nd':
    - match: pcre
    - nd.vclaim.batch.dev

## nd-vclaim-consumer
  'consumer\d+\w\.stg\.vclaim.nd':
    - match: pcre
    - nd.vclaim.consumer.dev

## nd-vclaim-api
  'api\d+\w\.stg\.vclaim.nd':
    - match: pcre
    - nd.vclaim.api.dev

## nd-vbenefit-batch
  'batch\d+\w\.stg\.vbenefit.nd':
    - match: pcre
    - nd.vbenefit.batch.dev

## nd-tconfig-api
  'api\d+\w\.stg\.tconfig.nd':
    - match: pcre
    - nd.tconfig.api.dev

## nd-vbenefit-api
  'api\d+\w\.stg\.vbenefit.nd':
    - match: pcre
    - nd.vbenefit.api.dev

## nd-vbenefit-web
  'web\d+\w\.stg\.vbenefit.nd':
    - match: pcre
    - nd.vbenefit.web.dev

## nd-paymentsettlegw-api
  'api\d+\w\.stg\.paymentsettlegw.nd':
    - match: pcre
    - nd.paymentsettlegw.api.dev

## nd-displayhistory-api
  'api\d+\w\.stg\.displayhistory.nd':
    - match: pcre
    - nd.displayhistory.api.stg

## nd-analytics-gateway
  'api\d+\w\.stg\.analyticsgw.nd':
    - match: pcre
    - nd.analytics.gateway.dev

## nd-vuser-api
  'api\d+\w\.stg\.vuser.nd':
    - match: pcre
    - nd.vuser.api.dev

## nd-vorder-batch
  'batch\d+\w\.stg\.vorder.nd':
    - match: pcre
    - nd.vorder.batch.dev

## nd-vmessage-web
  'web\d+\w\.stg\.vmessage.nd':
    - match: pcre
    - nd.vmessage.web.dev

## nd-vabtest-web
  'web\d+\w\.stg\.vabtest.nd':
    - match: pcre
    - nd.vabtest.web.dev
    - nd.vabtest.web.jdk11

## nd-wtalk-consumer
  'consumer\d+\w\.stg\.wtalk.nd':
    - match: pcre
    - nd.wtalk.consumer.qa

## nd-vindexer-batch
  'indexer\d+.stg\.vsearch.nd':
    - match: pcre
    - nd.vindexer.batch.dev
    - nd.vindexercatalog.batch.dev
    - nd.vdictionary.batch.dev
    - nd.vkeywordindexer.batch.dev

## nd-vmessage-api
  'api\d+\w\.stg\.vmessage.nd':
    - match: pcre
    - nd.vmessage.api.dev

## nd-vsearch-api
  'api\d+\w\.stg\.vsearch.nd':
    - match: pcre
    - nd.vsearch.api.dev
    - nd.vsearch.api.stg

## nd-vmessage-batch
  'batch\d+\w\.stg\.vmessage.nd':
    - match: pcre
    - nd.vmessage.batch.dev

## nd-vmessage-consumer 
  'consumer\d+\w\.stg\.vmessage.nd':
    - match: pcre
    - nd.vmessage.consumer.dev

## nd-display-api
  'api\d+\w\.stg\.display.nd':
    - match: pcre
    - nd.display.api.dev

## nd-vorder-web
  'web\d+\w\.stg\.vorder.nd':
    - match: pcre
    - nd.vorder.web.dev

## nd-vcrawling-batch
  'batch\d+\w\.stg\.vcrawling.nd':
    - match: pcre
    - nd.vcrawling.batch.dev

## nd-visionaidata-api
  'data-api\d+\w\.stg\.visionaiservice.nd':
    - match: pcre
    - nd.visionaidata.api.dev

## nd-wpush-api
  'api\d+\w\.stg\.wpush.nd':
    - match: pcre
    - nd.wpush.api.dev

## nd-vshipping-api
  'api\d+\w\.stg\.vshipping.nd':
    - match: pcre
    - nd.vshipping.api.dev

## nd-vorder-api
  'api\d+\w\.stg\.vorder.nd':
    - match: pcre
    - nd.vorder.api.dev

## nd-producthistory-api
  'api\d+\w\.stg\.product-history.nd':
    - match: pcre
    - nd.producthistory.api.dev

## nd-shipping-batch
  'batch\d+\w\.stg\.shipping.nd':
    - match: pcre
    - nd.shipping.batch.dev

## nd-vseller-web
  'web\d+\w\.stg\.vseller.nd':
    - match: pcre
    - nd.vseller.web.dev

## nd-vboa-web
  'web\d+\w\.stg\.vboa.nd':
    - match: pcre
    - nd.vboa.web.dev

## nd-vfront-web
  'web\d+\w\.stg\.vfront.nd':
    - match: pcre
    - nd.vfront.web.dev

## nd-vboa-api
  'api\d+\w\.stg\.vboa.nd':
    - match: pcre
    - nd.vboa.api.dev

## nd-vseller-api
  'api\d+\w\.stg\.vseller.nd':
    - match: pcre
    - nd.vseller.api.dev

## nd-adminpayplace-web
  'web\d+\w\.stg\.admin.pg':
    - match: pcre
    - pg.adminpayplace.web.dev

## nd-partnerpayplace-web
  'web\d+\w\.stg\.partner.pg':
    - match: pcre
    - pg.partnerpayplace.web.dev

## nd-vcontent-batch
  'batch\d+\w\.stg\.vcontent.nd':
    - match: pcre
    - nd.vcontent.batch.dev
    - nd.vweblog.batch.dev

## nd-vmypage-api
  'api\d+\w\.stg\.vmypage.nd':
    - match: pcre
    - nd.vmypage.apitemp.dev

## nd-v-gateway
  'gateway\d+\w\.stg\.v.nd':
    - match: pcre
    - nd.v.gateway.dev

## nd-vapi-gateway
  'gateway\d+\w\.stg\.vapi.nd':
    - match: pcre
    - nd.vapi.gateway.dev

## nd-vfront-api
  'api\d+\w\.stg\.vfront.nd':
    - match: pcre
    - nd.vfront.api.dev

## nd-vcontent-api
  'api\d+\w\.stg\.vcontent.nd':
    - match: pcre
    - nd.vcontent.api.dev

## nd-vcms-api
  'api\d+\w\.stg\.vcms.nd':
    - match: pcre
    - nd.vcms.api.dev

## nd-vcms-web
  'web\d+\w\.stg\.vcms.nd':
    - match: pcre
    - nd.vcms.web.dev

## nd-vapp-api
  'api\d+\w\.stg\.vapp.nd':
    - match: pcre
    - nd.vapp.api.dev

## nd-relay-api
  'api\d+\w\.stg\.relay.nd':
    - match: pcre
    - nd.relay.api.appjar
    - nd.relay.api.stg

## nd-test-stg
  'salt02b.stg.test.internal.example.org':
    - nd.test.api.dev
    - nd.test.api.stg

## nd-test-salt03
  'salt03b.stg.test.internal.example.org':
    - nd.test.app.stg

## nd-specialprice-api
  'api\d+\w\.stg\.specialprice.nd':
    - match: pcre
    - nd.specialprice.api.dev

## nd-wmember-api
  'api\d+\w\.stg\.wmember.nd':
    - match: pcre
    - nd.wmember.api.dev

## nd-wbenefit-api
  'api\d+\w\.stg\.wbenefit.nd':
    - match: pcre
    - nd.wbenefit.api.dev

## nd-wbenefitcalculator-app
  'calculator\d+\w\.stg\.wbenefit.nd':
    - match: pcre
    - nd.wbenefit.calculator.dev

## nd-pointsaving-api
  'api\d+\w\.stg\.pointsaving.nd':
    - match: pcre
    - nd.pointsaving.api.dev
    - nd.pointsaving.api.stg

## nd-promotioncomper-api
  'api\d+\w\.stg\.promotioncomper.nd':
    - match: pcre
    - nd.promotioncomper.api.dev

## nd-promotionentry-api
  'api\d+\w\.stg\.promotionentry.nd':
    - match: pcre
    - nd.promotionentry.api.dev

## nd-mart-api
  'api\d+\w\.stg\.mart.nd':
    - match: pcre
    - nd.mart.api.dev

## nd-lwuser-api
  'api\d+\w\.stg\.lwuser.nd':
    - match: pcre
    - nd.lwuser.api.dev

## nd-globalwms-web
  'web\d+\w\.stg\.globalwms.nd':
    - match: pcre
    - nd.globalwms.web.dev

##nd-couponsearch
  'app\d+\w\.stg\.coupontarget\.nd\.':
    - match: pcre
    - nd.coupontarget.batch.dev

  'app\d+\w\.stg\.couponupdate\.nd\.':
    - match: pcre
    - nd.couponupdate.batch.dev

##nd-ticketflexible-api
  'api\d+\w\.stg\.ticketflexible.nd':
    - match: pcre
    - nd.ticketflexible.api.dev

##nd-ticketservice-api
  'api\d+\w\.stg\.ticketservice.nd':
    - match: pcre
    - nd.ticketservice.api.dev

## nd-wsupport-api
  'api\d+\w\.stg\.wsupport.nd':
    - match: pcre
    - nd.wsupport.api.dev

## nd-settlesupport-api
  'api\d+\w\.stg\.settlesupport.nd':
    - match: pcre
    - nd.settlesupport.api.dev

## nd-settlesupport-batch
  'batch\d+\w\.stg\.settlesupport.nd':
    - match: pcre
    - nd.settlesupport.batch.dev

##nd-ticketdelivery-gw
  'gateway\d+\w\.stg\.ticketdelivery.nd':
    - match: pcre
    - nd.ticketdelivery.gw.dev

##nd-ticketservice-config
  'config\d+\w\.stg\.ticketservice.nd':
    - match: pcre
    - nd.ticketservice.config.dev

##nd-ticketinternal-api
  'api\d+\w\.stg\.ticketinternal.nd':
    - match: pcre
    - nd.ticketinternal.api.dev

##nd-ticketexternal-api
  'api\d+\w\.stg\.ticketexternal.nd':
    - match: pcre
    - nd.ticketexternal.api.dev

##nd-ticketmessage-api
  'api\d+\w\.stg\.ticketmessage.nd':
    - match: pcre
    - nd.ticketmessage.api.dev

##nd-ticketbatch-api
  'api\d+\w\.stg\.ticketbatch.nd':
    - match: pcre
    - nd.ticketbatch.api.dev

##wmp-tvendor-api
  'api\d+\w\.stg\.tvendor.wmp':
    - match: pcre
    - wmp.tvendor.api.dev

##wmp-tourcoupon-batch
  'batch\d+\w\.stg\.tourcoupon\.nd':
    - match: pcre
    - wmp.tourcoupon.batch.dev

##nd-ocrjudge-api
  'api\d+\w\.stg.ocrjudge.nd':
    - match: pcre
    - nd.ocrjudge.api.dev

##nd-ocrinspect-api
  'api\d+\w\.stg.ocrinspect.nd':
    - match: pcre
    - nd.ocrinspect.api.dev

##nd-ocrinspect-batch
  'batch\d+\w.stg.ocrinspect.nd':
    - match: pcre
    - nd.ocrinspect.batch.dev

##nd-frontpartner-api
  'api\d+\w\.stg\.frontpartner.nd':
    - match: pcre
    - nd.frontpartner.api.dev

## nd-paymentalarm-api
  'api\d+\w\.stg\.paymentalarm.nd':
    - match: pcre
    - nd.paymentalarm.api.dev

## wmp-sessioncontrol-api
  'api\d+\w\.stg\.sessioncontrol.wmp':
    - match: pcre
    - wmp.sessioncontrol.api.dev

## nd-spass-api
  'api\d+\w\.stg\.spass.nd':
    - match: pcre
    - nd.spass.api.dev

## liveorderlist
  'api\d+\w\.stg\.liveorderlist\.nd':
    - match: pcre
    - nd.liveorderlist.api.dev

## orderlistcomposite
  'api\d+\w\.stg\.orderlistcomposite\.nd':
    - match: pcre
    - nd.orderlistcomposite.api.dev

  'api\d+[a-z]\.stg\.epes\.nd':
    - match: pcre
    - nd.epes.api.dev


  'web\d+[a-z]\.stg\.epes\.nd':
    - match: pcre
    - nd.epes.web.dev


  'api\d+[a-z]\.stg\.epes\.wmp':
    - match: pcre
    - nd.epes.api.dev


  'web\d+[a-z]\.stg\.epes\.wmp':
    - match: pcre
    - nd.epes.web.dev



## nd-backoffice-gateway
  'gateway\d+\w\.stg\.backoffice\.nd':
    - match: pcre
    - nd.backoffice.gateway.dev

## nd-internal-gateway
  'gateway\d+\w\.stg\.internal\.nd':
    - match: pcre
    - nd.internal.gateway.dev

## t-img
  'api01a\.stg\.tupload.wmp':
    - match: pcre
    - wmp.tupload.web.dev

### culture
  'web\d+[a-z]\.stg\.taffiliate\.wmp':
    - match: pcre
    - wmp.taffiliate.web.dev

  'web\d+[a-z]\.stg\.ticket\.wmp':
    - match: pcre
    - wmp.ticket.web.dev

  'web\d+[a-z]\.stg\.mticket\.wmp':
    - match: pcre
    - wmp.mticket.web.dev

  'api\d+[a-z]\.stg\.ticket\.wmp':
    - match: pcre
    - wmp.ticket.api.dev

  'batch\d+[a-z]\.stg\.ticket\.wmp':
    - match: pcre
    - wmp.ticket.batch.dev
    - wmp.ticket.batch.stg

  'web\d+[a-z]\.stg\.onestop\.wmp':
    - match: pcre
    - wmp.onestop.web.dev

  'app\d+[a-z]\.stg\.onestop\.wmp':
    - match: pcre
    - wmp.onestop.app.dev

  'api\d+[a-z]\.stg\.onestop\.wmp':
    - match: pcre
    - wmp.onestop.api.dev

  'web\d+[a-z]\.stg\.tadmin\.wmp':
    - match: pcre
    - wmp.tadmin.web.dev

  'web\d+[a-z]\.stg\.tpartner\.wmp':
    - match: pcre
    - wmp.tpartner.web.dev

# nd-rms-batch
  'batch\d+[a-z]+\.stg\.rms.nd':
    - match: pcre
    - nd.rms.batch.stg

  'batch\d+\.stg\.rms\.nd':
    - match: pcre
    - nd.rms.batch.stg

## nd-listingsearch-api
  'api\d+[a-z]\.stg\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.api.dev
    - nd.listingsearch.api.stg
    - nd.listingsearch.engine.dev
    - nd.listingsearch.engine.stg

## nd-listingsearch-engine
  'engine\d+[a-z]\.stg\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.engine.dev
    - nd.listingsearch.engine.stg

## nd-listingsearch-index
  'index\d+[a-z]\.stg\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.engine.dev
    - nd.listingsearch.engine.stg
    - wmp.fashion.indexer.dev
    - wmp.fashion.indexercmswsin.dev
    - nd.catalog.batch.dev

  'kibana\d+\w\.stg\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.engine.dev
    - nd.listingsearch.engine.stg

## nd-listingsearch-batch
  'batch\d+\w\.stg\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.engine.dev
    - nd.listingsearch.engine.stg

## nd-tupload-api
  'api\d+\w\.stg\.tupload.wmp':
    - match: pcre
    - wmp.tupload.api.dev


## tcrypto-api
  'api\d+[a-z]+\.stg\.tcryptokey.wmp':
    - match: pcre
    - wmp.tcryptokey.api.dev

## wmp-partneralarm-batch
  'batch\d+[a-z]\.stg\.partneralarm\.wmp':
    - match: pcre
    - wmp.partneralarm.batch.dev

## wmp-rcmdad-api
  'srch-api\d+[a-z]\.stg\.rcmdad\.wmp':
    - match: pcre
    - wmp.rcmdad.api.dev

## coupon-issuer ( legacy coupon-api )
  'issuer\d+[a-z]\.stg\.coupon\.wmp':
    - match: pcre
    - wmp.coupon.issuer.dev

## wpay-yellow-api
  'api\d+[a-z]\.stg\.yellow\.wpay':
    - match: pcre
    - wpay.yellow.api.dev

## wpay-yellow-redis
  'redis\d+[a-z]\.stg\.yellow\.wpay':
    - match: pcre
    - wpay.yellow.redis.dev

## nd-totalsearch-api
  'api\d+[a-z]\.stg\.totalsearch\.nd':
    - match: pcre
    - nd.totalsearch.api.dev
    - nd.totalsearch.api.stg
    - nd.totalsearch.engine.dev
    - nd.totalsearch.engine.stg

## nd-totalsearch-engine
  'engine\d+[a-z]\.stg\.totalsearch\.nd':
    - match: pcre
    - nd.totalsearch.engine.dev
    - nd.totalsearch.engine.stg

## nd-totalsearch-index
  'index\d+[a-z]\.stg\.totalsearch\.nd':
    - match: pcre
    - nd.totalsearch.engine.dev
    - nd.totalsearch.engine.stg

## nd-totalsearch-index
  'index-engine\d+[a-z]\.stg\.totalsearch\.nd':
    - match: pcre
    - nd.totalsearch.engine.dev
    - nd.totalsearch.engine.stg

## nd-totalsearch-index
  'kibana\d+[a-z]\.stg\.totalsearch\.nd':
    - match: pcre
    - nd.totalsearch.engine.dev
    - nd.totalsearch.engine.stg

## nd-mypage-api
  'api\d+[a-z]\.stg\.mypage\.nd':
    - match: pcre
    - nd.mypage.api.dev

## nd-searchaddr-api
  'api\d+[a-z]\.stg\.searchaddr\.nd':
    - match: pcre
    - nd.searchaddr.api.dev
    - nd.searchaddr.api.stg
    - nd.searchaddr.engine.dev
    - nd.searchaddr.engine.stg

## nd-searchaddr-engine
  'engine\d+[a-z]\.stg\.searchaddr\.nd':
    - match: pcre
    - nd.searchaddr.engine.dev
    - nd.searchaddr.engine.stg

## nd-searchaddr-kibana
  'kibana\d+[a-z]\.stg\.searchaddr\.nd':
    - match: pcre
    - nd.searchaddr.engine.dev
    - nd.searchaddr.engine.stg

## nd-msearch-web
  'web\d+[a-z]\.stg\.msearch\.nd':
    - match: pcre
    - nd.msearch.web.dev

## nd-search-web
  'web\d+[a-z]\.stg\.search\.nd':
    - match: pcre
    - nd.search.web.dev

## nd-specialsearch-api
  'api\d+[a-z]\.stg\.specialsearch\.nd':
    - match: pcre
    - nd.specialsearch.api.dev
    - nd.specialsearch.api.stg
    - tomcat.8570

## wmp-ep-batch
  'rss\d+\.stg\.stat\.wmp':
    - match: pcre
    - wmp.ep.batch.dev

## nd-extservice-api
  'api\d+[a-z]\.stg\.extservice\.nd':
    - match: pcre
    - nd.extservice.api.dev
    - nd.extservice.api.stg

## nd-benefit-api
  'api\d+[a-z]\.stg\.benefit\.nd':
    - match: pcre
    - nd.benefit.api.dev
    - nd.benefit.api.stg

## wmp-sa-web
  'web\d+[a-z]\.stg\.sa\.wmp':
    - match: pcre
    - wmp.sa.web.dev

## batch
  'job\d+[a-z]\.stg\.batch.nd':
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
    - nd.specialsearch.batch.dev
    - nd.user.batch.dev
    - nd.point.batch.dev
    - nd.review.batch.dev
    - nd.searchaddr.engine.dev
    - nd.searchaddr.engine.stg
    - nd.benefit.batch.dev
    - nd.wdisplay.batch.dev
    - nd.relay.batch.dev
    - nd.internalsearch.batch.dev
    - nd.delivery.batch.dev



## nd-product-batch
  'batch\d+\w\.stg.product.nd':
    - match: pcre
    - nd.product.batch.dev
    - nd.product.batch.stg

## nd-wmember-batch
  'batch\d+\w\.stg.wmember.nd':
    - match: pcre
    - nd.wmember.batch.dev

## wmp-wmars-api
  'api\d+[a-z]\.stg\.wmars\.wmp':
    - match: pcre
    - wmp.wmars.api.dev

## wmp-sdg-api
  'api\d+[a-z]\.stg\.apppush\.wmp':
    - match: pcre
    - wmp.push.api.dev

## wmp-sdg-api
  'api\d+[a-z]\.stg\.sdg\.wmp':
    - match: pcre
    - wmp.sdg.api.dev

## nd-material-api
  'api\d+[a-z]\.stg\.material\.nd':
    - match: pcre
    - nd.material.api.dev

## nd-app-api
  'api\d+[a-z]\.stg\.app\.nd':
    - match: pcre
    - nd.app.api.dev
    - nd.app.api.stg

## hiddenprice.wmp
  'web\d+[a-z]\.stg\.hiddenprice\.wmp':
    - match: pcre
    - wmp.hiddenprice.web.dev

## nd-edge-nd
  'api\d+[a-z]\.stg\.edge.nd':
    - match: pcre
    - nd.edge.api.dev
    - nd.edge.api.stg


## nd-exauth-api
  'api\d+[a-z]\.stg\.exauth.nd':
    - match: pcre
    - nd.exauth.api.dev
    - nd.exauth.api.stg

## nd facebook api
  'api\d+[a-z]\.stg\.facebook.nd':
    - match: pcre
    - nd.facebook.api.dev
    - nd.facebook.api.stg

## nd search api
  'api01b.stg.search.internal.example.org':
    - nd.search.api.dev
    - nd.search.api.stg

  'relay\d+\.stg\.coffing\.wmp':
    - match: pcre
    - coffing-relay

  'relay\d+[a-z]\.stg\.wmpo\.wmp':
    - match: pcre
    - coffing-relay

  'api\d+\w\.stg.gw.nd':
    - match: pcre
    - nd.gw.api.dev
    - nd.gw.api.stg


## partner api
  'api\d+\w\.stg\.partner\.wmp':
    - match: pcre
    - wmp.partner.api.dev


## batch
  'batch01a.stg.payment.internal.example.org':
    - nd.payment.batch.dev

## paydoc api
  'api01b.stg.paydoc.internal.example.org':
    - nd.paydoc.api.dev
    - nd.paydoc.api.stg

## paydoc api
  'api01a.stg.paydoc.internal.example.org':
    - nd.paydoc.api.dev
    - nd.paydoc.api.stg


  'batch\d+[a-z]\.stg\.datasync\.nd\.':
    - match: pcre
    - nd.datasync.batch.dev

  'api01.stg.listing-srch.internal.example.org':
    - listing-search.api.dev
    - listing-search.api.dev-deploy
    - listing-search.indexer.dev-jar
    - listing-search.indexer.dev-script

  'web01b.stg.dep.internal.example.org':
    - deposit-web

  'app01a.stg.front.internal.example.org':
    - nd.front.app.dev
    - nd.front.app.stg

## nd-appext-api
  'app\d+[a-z]\.stg\.ext\.nd':
    - match: pcre
    - nd.appext.app.dev
    - nd.appext.app.stg

  'app01a.stg.escrow.internal.example.org':
    - nd.escrow.app.stg

  'api\d+\.stg\.review\.wmp*':
    - match: pcre
    - review.dev
    - review.stg

  'api01b.stg.wms.internal.example.org':
    - nd.wms.api.dev
    - nd.wms.api.stg

  'api01b.stg.dealsearch.internal.example.org':
    - nd.dealsearch.api.dev

  'web01a.stg.zipkin.internal.example.org':
    - nd.zipkin.web.dev

  'web\d+\.stg\.static.wmp':
    - match: pcre
    - static-web.dev

  'web\d+\.stg\.search-front.wmp':
    - match: pcre
    - search-front
    - domain_fe_package

  'web\d+\.stg\.search-front-seller.wmp':
    - match: pcre
    - search-front
    - domain_fe_package

  'batch01.stg.ods.internal.example.org':
    - tnc-ods-batch

  'send-api\d+\.stg\.mgw\.wmp':
    - match: pcre
    - mgw-send-api

  'gw\d+\.stg\.newbiz.wmp':
    - match: pcre
    - newbiz-gw.stg

  'ext-api\d+\w\.stg\.member.wmp':
    - match: pcre
    - ext-member-api.stg

  'dapi\d+\.stg\.samsung-pass.wmp':
    - match: pcre
#    - dev
#    - samsung-pass
#    - samsung-pass.dev
    - wmp.samsungpass.api.dev

########################################################
# wmp ad system - staging zone
#
  'access-api\d+[a-z]\.stg\.adcenter\.wmp':
    - match: pcre
    - ad.access.api.dev

  'web01b.stg.ad.internal.example.org':
    - ad.web.dev
    - ad.web.stg

  'api01a.stg.ad.internal.example.org':
    - ad.api.dev

  'adcenter-api01b.stg.ad.internal.example.org':
    - ad.api.dev

  'adcenter\d+[a-z]\.stg\.search\.wmp':
    - match: pcre
    - ad.search.gw.dev
    - ad.internal.api.dev

  'adcenter-api\d+[a-z]\.stg\.search\.wmp':
    - match: pcre
    - ad.search.api.dev

## culture gateway
  'gw\d+[a-z]\.stg\.culture.nd':
    - match: pcre
    - nd.culture.gw.dev
    - nd.culture.gw.stg

  'api\d+[a-z]\.stg\.outsettle\.nd':
    - match: pcre
    - nd.outsettle.api.dev
    - nd.outsettle.api.stg

  'web\d+[a-z]\.stg\.waffiliate.nd':
    - match: pcre
    - nd.waffiliate.web.dev
    - nd.waffiliate.web.stg

  'api\d+\w\.stg\.cryptokey\.nd':
    - match: pcre
    - nd.cryptokey.api.dev
    - nd.cryptokey.api.stg

  'api\d+\w\.stg\.prerender\.nd':
    - match: pcre
    - nd.prerender.api.dev
    - nd.prerender.api.prod

## nd-user-api
  'api\d+\w\.stg\.user\.nd':
    - match: pcre
    - nd.user.api.dev
    - nd.user.api.stg

  'api\d+\w\.stg\.assist\.nd':
    - match: pcre
    - nd.assist.api.dev
    - nd.assist.api.stg

  'api\d+\w\.stg\.deal\.nd':
    - match: pcre
    - nd.deal.api.appjar
    - nd.deal.api.qa2

  'api\d+\w\.stg\.fdeal\.nd':
    - match: pcre
    - nd.fdeal.api.dev

  'api\d+\w\.stg\.front\.nd':
    - match: pcre
    - nd.front.api.dev

  'api\d+\w\.stg\.escrow\.nd':
    - match: pcre
    - nd.escrow.api.dev
    - nd.escrow.api.stg

  'api\d+\w\.stg\.escrowadmin\.nd':
    - match: pcre
    - nd.escrowadmin.api.dev
    - nd.escrowadmin.api.stg

  'api\d+[a-z]\.stg\.escrowext\.nd':
    - match: pcre
    - nd.escrowext.api.dev
    - nd.escrowext.api.stg

  'api\d+\w\.stg\.payment\.nd':
    - match: pcre
    - nd.payment.api.dev
    - nd.payment.api.stg

  'api\d+\w\.stg\.admin\.nd':
    - match: pcre
    - nd.admin.api.dev
    - nd.admin.api.stg

  'api\d+\w\.stg\.partner\.nd':
    - match: pcre
    - nd.partner.api.dev

   # nd-upload-api
  'api((?!03a|03b)\d+\w)\.stg\.upload\.nd':
    - match: pcre
    - nd.upload.api.appjar
    - nd.upload.api.appjarstg
 
  'api03b\.stg\.upload\.nd':
    - match: pcre
    - nd.upload.api.dev
    - nd.upload.api.stg
    - nd.view.web.dev
    - aws.nd_project.iam.nd-view-fuse

  'api\d+\w\.stg\.review\.nd':
    - match: pcre
    - nd.review.api.dev
    - nd.review.api.stg

  'api\d+\w\.stg\.board\.nd':
    - match: pcre
    - nd.board.api.dev
    - nd.board.api.stg

  'api\d+\w\.stg\.authority\.nd':
    - match: pcre
    - nd.authority.api.dev
    - nd.authority.api.stg

  'api\d+\w\.stg\.promotion\.nd':
    - match: pcre
    - nd.promotion.api.dev

  'api\d+\w\.stg\.settle\.nd':
    - match: pcre
    - nd.settle.api.dev
    - nd.settle.api.stg

  'api\d+\w\.stg\.mail\.nd':
    - match: pcre
    - nd.mail.api.dev
    - nd.mail.api.stg

  'api\d+\w\.stg\.message\.nd':
    - match: pcre
    - nd.message.api.dev
    - nd.message.api.stg

  'api\d+\w\.stg\.config\.nd':
    - match: pcre
    - nd.config.api.dev
    - nd.config.api.stg

  'api\d+\w\.stg\.sap\.nd':
    - match: pcre
    - nd.sap.api.dev
    - nd.sap.api.stg

  'web\d+\.stg\.front\.nd':
    - match: pcre
    - nd.front.web.dev
    - nd.front.web.stg

  'web\d+\w\.stg\.escrow\.nd':
    - match: pcre
    - nd.escrow.web.dev
    - nd.escrow.web.stg

  'web\d+\w\.stg\.mobile\.nd':
    - match: pcre
    - nd.mobile.web.dev
    - nd.mobile.web.stg

  'web\d+\w\.stg\.partner\.nd':
    - match: pcre
    - nd.partner.web.dev
    - nd.partner.web.stg

  'web\d+\.stg\.admin\.nd':
    - match: pcre
    - nd.admin.web.dev
    - nd.admin.web.stg

  'web\d+\w\.stg\.admin\.nd':
    - match: pcre
    - nd.admin.web.dev
    - nd.admin.web.stg

  'web\d+\w\.stg\.rms\.nd':
    - match: pcre
    - nd.rms.web.dev
    - nd.rms.web.stg

  'web\d+\w\.stg\.static\.nd':
    - match: pcre
    - nd.static.web.dev

  'batch\d+\.stg\.deal\.nd':
    - match: pcre
    - nd-deal-batch


  'batch\d+\.stg\.escrow\.nd':
    - match: pcre
    - nd-escrow-batch

  'api\d+\w\.stg\.shipping\.nd':
    - match: pcre
    - nd.shipping.api.dev
    - nd.shipping.api.stg

  'api\d+\w\.stg\.delivery\.nd':
    - match: pcre
    - nd.delivery.api.dev

  'api\d+\w\.stg\.delivery.nd':
    - match: pcre
    - nd.delivery.api.dev

  'api\d+\w\.stg\.shortcut\.nd':
    - match: pcre
    - nd.shortcut.api.dev
    - nd.shortcut.api.stg

  'web\d+\w\.stg\.shortcut\.nd':
    - match: pcre
    - nd.shortcut.web.dev2

  'api\d+\w\.stg\.coupon\.nd':
    - match: pcre
    - nd.coupon.api.dev
    - nd.coupon.api.stg
    - tomcat.8570

  'web\d+\w\.stg\.escrow-mobile\.nd':
    - match: pcre
    - nd.escrowmobile.web.dev
    - nd.escrowmobile.web.stg

  'api\d+\w?\.stg\.w\.nd':
    - match: pcre
    - nd.w.api.dev
    - nd.w.api.stg

  'cache-api\d+\.stg\.seller\.wmp':
    - match: pcre
    - seller-cache-api
    - seller-cache-api.stg
    - front-cache-proxy

  'cache-batch\d+\.stg\.seller\.wmp':
    - match: pcre
    - seller-cache-batch
    - seller-cache-batch.stg

  'deal-api\d+\.stg.seller.wmp':
    - match: pcre
    - seller.deal-api.dev

  'auth-api\d+\.stg.seller.wmp':
    - match: pcre
    - seller.auth-api.dev

  'api\d+\.stg\.join\.wmp':
    - match: pcre
    - join

  'internal-api\d+\.test\.wmp':
    - match: pcre
    - rms_batch

  '*.test.sch.wmp*':
    - datagathering.common
    - datagathering.stg

  'cache-batch01b.stg.front.internal.example.org':
    - front-cache-batch.dev
    - front-cache-batch.stg
    - wmp.front.coupon.batch.dev

  'api01.stg.members.internal.example.org':
    - members.api.dev

  'web01.stg.members.internal.example.org':
    - members.web.dev

  'api\d+\.stg\.samsung-pass.wmp':
    - match: pcre
    - wmp.samsungpass.api.dev
#    - samsung-pass
#    - samsung-pass.stg

  'cache-api01b.stg.front.internal.example.org':
    - front-cache-api.dev

  'web\d+\.stg\.promotion\.wmp':
    - match: pcre
    - promotion-web.dev
    - promotion-web.stg

  'gw-api\d+\.stg\.promotion\.wmp':
    - match: pcre
    - promotion-gw.dev
    - promotion-gw.stg

  'config-api\d+\.stg\.promotion\.wmp':
    - match: pcre
    - promotion-config.dev
    - promotion-config.stg

  'composite-api\d+\.stg\.promotion\.wmp':
    - match: pcre
    - promotion-composite.dev
    - promotion-composite.stg

  'sitemanage-api\d+\.stg\.promotion\.wmp':
    - match: pcre
    - promotion-sitemanage.dev
    - promotion-sitemanage.stg

  'member-api\d+\.stg\.promotion\.wmp':
    - match: pcre
    - promotion-member.dev
    - promotion-member.stg

  'deal-except-api\d+\.stg\.promotion\.wmp':
    - match: pcre
    - promotion-deal-except.dev
    - promotion-deal-except.stg

  'api\d+a\.stg\.point\.wmp':
    - match: pcre
    - point-api.dev
    - point-api.stg
    - point-batch.dev
    - point-batch.stg

# new point-api
  'api\d+\w\.stg\.point\.nd':
    - match: pcre
    - nd.point.api.dev

# new point-job
  'job\d+\w\.stg\.point\.nd':
    - match: pcre
    - nd.point.job.dev


  'api\d+\.stg.deal-coupon\.wmp':
    - match: pcre
    - wslab_deal_coupon_api.stg
    - deal-coupon-api.dev
    - deal-coupon-api.stg
    - deal-coupon-batch.dev
    - deal-coupon-batch.stg

  'api\d+\.stg.member.wmp':
    - match: pcre
    - member-api.dev
    - member-api.stg

  'config-api\d+\.stg.apigw.example.internal':
    - match: pcre
    - config-api.dev
    - config-api.stg

  'external-api\d+\.stg.apigw.example.internal':
    - match: pcre
    - external-gateway.dev
    - external-gateway.stg

  'web\d+\.stg.settlement\.wmp':
    - match: pcre
    - tnc-settlement-web.stg

  'api\d+\.stg.settlement\.wmp':
    - match: pcre
    - tnc-settlement-api.stg
    - tnc-settlement-batch.stg

  'api\d+\.stg.deal-except\.wmp':
    - match: pcre
    - deal-except
    - deal-except.stg

  'admin\d+\.stg.mgw\.wmp':
    - match: pcre
    - mgw-admin.stg

  'receive-api\d+\.stg.mgw\.wmp':
    - match: pcre
    - mgw-receive-api.stg

  'api\d+\.stg.sitemanage.wmp':
    - match: pcre
    - sitemanage-api.dev
    - sitemanage-api.stg

  'composite-api\d+\.stg.apigw.example.internal':
    - match: pcre
    - composite-api.dev
    - composite-api.stg

  'web\d+\.stg.point.wmp':
    - match: pcre
    - point-web.stg

  'gw01b.stg.point.internal.example.org':
    - wmp.point.gw.dev

  'api\d+\w.stg.liveinfo.wmp':
    - match: pcre
    - wmp.liveinfo.api.dev
    - tomcat.liveinfo

## wmp-opmonitor-batch
  'batch\d+[a-z]\.stg\.opmonitor\.wmp':
    - match: pcre
    - wmp.opmonitor.batch.dev

  'web\d+[a-z]*\.stg.front.telemart':
    - match: pcre
    - telemart.front.web.dev

  'web01.stg.mng.internal.example.org':
    - gagamel-front-web.dev

  'web01.stg.biz.internal.example.org':
    - gagamel-front-web.dev

  'web01.stg.front.internal.example.org':
    - gagamel-front-web.dev

  'web01.stg.pay.internal.example.org':
    - gagamel-front-web.dev

  'web01.stg.upload.internal.example.org':
    - gagamel-front-web.dev

  'api01.stg.dep.internal.example.org':
    - wmp.dep.api.dev

  'internal-api01.stg.pay.internal.example.org':
    - wmp.internal.api.dev

  'api01.stg.order.internal.example.org':
    - wmp.order.api.dev

  'web01.stg.admin.internal.example.org':
    - gagamel-admin-web.dev

  'web\d+.stg.batch.internal.example.org':
    - match: pcre
    - gagamel-admin-web.dev

  'api01b.stg.wpay.internal.example.org':
    - wpay-api.dev
    - wpay-api.stg

  'api01.stg.wpay.internal.example.org':
    - wpay-api.dev
    - wpay-api.stg

  'ext-api\d\d\.stg\.join\.wmp':
    - match: pcre
    - ext-api

  'ext-web\d\d\.stg\.join\.wmp':
    - match: pcre
    - ext-web

  'batch\d+\w.stg.categorysearch.nd':
    - match: pcre
    - nd.categorysearch.batch.dev

  'consumer\d+\w\.stg\.click\.nd':
    - match: pcre
    - ad.clickConsumer.batch.dev

  'consumer\d+\w\.stg\.view\.nd':
    - match: pcre
    - ad.viewConsumer.batch.dev

# nd-aml
  'app01b.stg.aml.internal.example.org':
    - nd.aml.dev

## W-MIND
  'api\d+[a-z]*\.stg.logreceiver.nd':
    - match: pcre
    - wmp.logm.kcollector.dev

  'job\d+[a-z]*\.stg.batchcluster.nd':
    - match: pcre
    - wmp.logm.kafkatobq.dev

## da-clickConsumer-batch
  'consumer\d+\w\.stg\.daclick\.nd':
    - match: pcre
    - ad.daclickConsumer.batch.dev

## da-viewConsumer-batch
  'consumer\d+\w\.stg\.daview\.nd':
    - match: pcre
    - ad.daviewConsumer.batch.dev

## ad-log-collector
  'collector\d+\w\.stg\.adlog\.nd':
    - match: pcre
    - ad.log.collector.dev

## wpay-pointjob-batch
  'job0\d[a-c].stg.pointwpay.nd':
    - match: pcre
    - wpay.pointjob.batch.dev

## nd-benefit-coupon-batch
  'app\d+\w.stg.benefitcouponbatch.nd':
    - match: pcre
    - nd.benefitcoupon.batch.dev
