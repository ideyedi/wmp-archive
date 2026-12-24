########################################################
# dev merge pillar date

base:
  '*.dev.*':
    - tomcat.dev
    - jenkins.dev
    - env.dev
    - memcache.dev
    - elasticsearch
    - ldap.nd.dev
    - pinpoint.dev
    - filebeat.dev
    - auditbeat.dev

## nd-settle-batch
  'batch\d+\w\.dev\.settle\.nd':
    - match: pcre
    - nd.settle.batch.dev

## nd-servicegw-ext
  'ext\d+\w\.dev\.servicegateway\.nd':
    - match: pcre
    - nd.servicegw.ext.dev

## nd-vobservatory-indexer
  'indexer\d+\w\.dev\.vobservatory\.nd':
    - match: pcre
    - nd.vobservatory.indexer.dev

## nd-datagrp-batch
  'batch\d+\w\.dev\.datagrp\.nd':
    - match: pcre
    - nd.datagrp.batch.dev

## nd-vabtestprocess-batch
  'processbatch\d+\w\.dev\.vabtest\.nd':
    - match: pcre
    - nd.vabtestprocess.batch.dev

## nd-vsearch-web
  'web\d+\w\.dev\.vsearch.nd':
    - match: pcre
    - nd.vsearch.web.dev

## nd-recommendservice-api
  'api\d+\w\.dev\.recommendservice.nd':
    - match: pcre
    - nd.recommendservice.api.dev

## nd-chatbotcti-api
  'api\d+\w\.dev\.chatbot-cti.nd':
    - match: pcre
    - nd.chatbotcti.api.dev

## nd-servicegw-batch
  'batch\d+\w\.dev\.servicegateway\.nd':
    - match: pcre
    - nd.servicegw.batch.dev

## nd-vforge-web
  'web\d+\w\.dev\.vforge\.nd':
    - match: pcre
    - nd.vforge.web.dev

## nd-vabtest-processor
  'processor\d+\w\.dev\.vabtest.nd':
    - match: pcre
    - nd.vabtest.processor.dev

## nd-vshare-web
  'web\d+\w\.dev\.vshare\.nd':
    - match: pcre
    - nd.vshare.web.dev
 
## nd-vrecommendation-preprocessor
  'preprocessor\d+\w\.dev\.vrecommendation\.nd':
    - match: pcre
    - nd.vrecommendation.preprocessor.dev
 
## nd-vemployee-api
  'api\d+\w\.dev\.vemployee\.nd':
    - match: pcre
    - nd.vemployee.api.dev
 
## nd-voauth2-api
  'api\d+\w\.dev\.voauth2.nd':
    - match: pcre
    - nd.voauth2.api.dev

## nd sticker api
  'api\d+\w\.dev\.sticker\.nd\.':
    - match: pcre
    - nd.sticker.api.dev
    - tomcat.9037

## nd-vobservatory-batch
  'batch\d+\w\.dev\.vobservatory.nd':
    - match: pcre
    - nd.vobservatory.batch.dev

## nd-internal-product-search-api
  'api\d+\w\.dev\.internal-product-search.nd':
    - match: pcre
    - nd.internalsearch.api.dev

## nd-servicegw-pc
  'web\d+\w.dev.servicegateway.nd':
    - match: pcre
    - nd.servicegw.pc.dev

## nd-servicegw-mweb
  'mweb\d+\w.dev.servicegateway.nd':
    - match: pcre
    - nd.servicegw.mweb.dev

## nd-servicegw-app
  'app\d+\w.dev.servicegateway.nd':
    - match: pcre
    - nd.servicegw.app.dev

## nd-servicegw-appext
  'appext\d+\w.dev.servicegateway.nd':
    - match: pcre
    - nd.servicegw.appext.dev

## nd-servicegw-search
  'search\d+\w.dev.servicegateway.nd':
    - match: pcre
    - nd.servicegw.search.dev

## nd-servicegw-msearch
  'msearch\d+\w.dev.servicegateway.nd':
    - match: pcre
    - nd.servicegw.msearch.dev

## nd-vobservatory-processor
  'processor\d+\w\.dev\.vobservatory.nd':
    - match: pcre
    - nd.vobservatory.processor.dev

## nd-vobservatory-preprocessor
  'preprocessor\d+\w\.dev\.vobservatory.nd':
    - match: pcre
    - nd.vobservatory.preprocessor.dev

## nd-vobservatory-api
  'api\d+\w\.dev\.vobservatory.nd':
    - match: pcre
    - nd.vobservatory.api.dev

## nd-vstats-batch
  'batch\d+\w\.dev\.vstats.nd':
    - match: pcre
    - nd.vstats.batch.dev

## nd-vstats-web
  'web\d+\w\.dev\.vstats.nd':
    - match: pcre
    - nd.vstats.web.dev
    - nd.vstats.proxy.dev

## nd-vproduct-api
  'api\d+\w\.dev\.vproduct.nd':
    - match: pcre
    - nd.vproduct.api.dev

## nd-messageproducer-api
  'api\d+\w\.dev\.message-producer.nd':
    - match: pcre
    - nd.messageproducer.api.dev

## nd-vtestapp-web
  'web\d+\w\.dev\.vtestapp.nd':
    - match: pcre
    - nd.vtestapp.web.dev

## nd-vlog-gateway
  'gateway\d+\w\.dev\.vlog.nd':
    - match: pcre
    - nd.vlog.gateway.dev

## nd-mydata-api
  'api\d+\w\.dev\.mydata':
    - match: pcre
    - nd.mydata.api.dev

## nd-vweblog-api
  'api\d+\w\.dev\.vweblog.nd':
    - match: pcre
    - nd.vweblog.api.dev

## nd-gatewayadmin-api
  'api\d+\w\.dev\.gateway-admin.nd':
    - match: pcre
    - nd.gatewayadmin.api.dev

## nd-springcloud-ticket
  'api\d+\w\.dev\.prsc.external.nd':
    - match: pcre
    - nd.springcloud.ticket.dev

## nd-springcloud-company
  'api\d+\w\.dev\.prsc.externalcompany.nd':
    - match: pcre
    - nd.springcloud.company.dev

## nd-springcloud-gateway
  'api\d+\w\.dev\.prsc.gateway.nd':
    - match: pcre
    - nd.springcloud.gateway.dev

## nd-springcloud-config
  'api\d+\w\.dev\.prsc.config.nd':
    - match: pcre
    - nd.springcloud.config.dev
    - nd.springcloud.eureka.dev

## nd-vetl-api
  'api\d+\w\.dev\.vetl.nd':
    - match: pcre
    - nd.vetl.api.dev

## nd-vreview-api
  'api\d+\w\.dev\.vreview.nd':
    - match: pcre
    - nd.vreview.api.dev

## wmp-listing-api
  'api\d+\w\.dev\.listing.nd':
    - match: pcre
    - wmp.listing.api.dev

## nd-vbenefit-batch
  'batch\d+\w\.dev\.vbenefit.nd':
    - match: pcre
    - nd.vbenefit.batch.dev

## nd-vorder-batch
  'batch\d+\w\.dev\.vclaim.nd':
    - match: pcre
    - nd.vclaim.batch.dev

## nd-vclaim-consumer
  'consumer\d+\w\.dev\.vclaim.nd':
    - match: pcre
    - nd.vclaim.consumer.dev

## nd-vclaim-api
  'api\d+\w\.dev\.vclaim.nd':
    - match: pcre
    - nd.vclaim.api.dev

## nd-vbenefit-api
  'api\d+\w\.dev\.vbenefit.nd':
    - match: pcre
    - nd.vbenefit.api.dev

## nd-vbenefit-calculator
  'calculator\d+\w\.dev\.vbenefit.nd':
    - match: pcre
    - nd.vbenefit.calculator.dev

## nd-vbenefit-web
  'web\d+\w\.dev\.vbenefit.nd':
    - match: pcre
    - nd.vbenefit.web.dev

## nd-tconfig-api
  'api\d+\w\.dev\.tconfig.nd':
    - match: pcre
    - nd.tconfig.api.dev

## nd-paymentsettlegw-api
  'api\d+\w\.dev\.paymentsettlegw.nd':
    - match: pcre
    - nd.paymentsettlegw.api.dev

## nd-displayhistory-api
  'api\d+\w\.dev\.displayhistory.nd':
    - match: pcre
    - nd.displayhistory.api.dev

## nd-analytics-gateway
  'api\d+\w\.dev\.analyticsgw.nd':
    - match: pcre
    - nd.analytics.gateway.dev

## nd-vuser-api
  'api\d+\w\.dev\.vuser.nd':
    - match: pcre
    - nd.vuser.api.dev

## nd-vorder-batch
  'batch\d+\w\.dev\.vorder.nd':
    - match: pcre
    - nd.vorder.batch.dev

## nd-vmessage-web
  'web\d+\w\.dev\.vmessage.nd':
    - match: pcre
    - nd.vmessage.web.dev

## nd-vabtest-web
  'web\d+\w\.dev\.vabtest.nd':
    - match: pcre
    - nd.vabtest.web.dev
    - nd.vabtest.web.jdk11

## nd-vabtest-web
  'web\d+\w\.dev\.vabtestpredev.nd':
    - match: pcre
    - nd.vabtestpredev.web.dev

## nd-vabtest-web
  'web\d+\w\.dev\.vabtestpreprod.nd':
    - match: pcre
    - nd.vabtestpreprod.web.dev

## group-recruit-admin
  'recruitadmindev.dev.wonders.work':
    - match: pcre
    - group.recruit.admin.dev

## group-recruit-api
  'recruitapidev.dev.wonders.work':
    - match: pcre
    - group.recruit.api.dev

## group-recruit-batch
  'recruitbatchdev.dev.wonders.work':
    - match: pcre
    - group.recruit.batch.dev

## group-recruit-front
  'recruitfrontdev.dev.wonders.work':
    - match: pcre
    - group.recruit.front.dev

## nd-vmessage-api
  'api\d+\w\.dev\.vmessage.nd':
    - match: pcre
    - nd.vmessage.api.dev

## nd-vsearch-api
  'api\d+\w\.dev\.vsearch.nd':
    - match: pcre
    - nd.vsearch.api.dev


## nd-vsearch-provider
  'api\d+\w\.dev\.vsearch-provider.nd':
    - match: pcre
    - nd.vsearch.provider.dev


## nd-vmessage-batch
  'batch\d+\w\.dev\.vmessage.nd':
    - match: pcre
    - nd.vmessage.batch.dev

## nd-vindexer-batch
  'indexer\d+.dev.vsearch.nd':
    - match: pcre
    - nd.vindexer.batch.dev
    - nd.vindexercatalog.batch.dev
    - nd.vdictionary.batch.dev
    - nd.vkeywordindexer.batch.dev
    - nd.vindexerpreprocessor.batch.dev

## nd-vmessage-consumer 
  'consumer\d+\w\.dev\.vmessage.nd':
    - match: pcre
    - nd.vmessage.consumer.dev

## nd-wtalk-consumer
  'consumer\d+\w\.dev\.wtalk.nd':
    - match: pcre
    - nd.wtalk.consumer.dev

## nd-display-api
  'api\d+\w\.dev\.display.nd':
    - match: pcre
    - nd.display.api.dev

## nd-vcrawling-batch
  'batch\d+\w\.dev\.vcrawling.nd':
    - match: pcre
    - nd.vcrawling.batch.dev


## nd-visionaidata-api
  'data-api\d+\w\.dev\.visionaiservice.nd':
    - match: pcre
    - nd.visionaidata.api.dev

## nd-vorder-web
  'web\d+\w\.dev\.vorder.nd':
    - match: pcre
    - nd.vorder.web.dev

## nd-vshipping-api
  'api\d+\w\.dev\.vshipping.nd':
    - match: pcre
    - nd.vshipping.api.dev

## nd-vorder-api
  'api\d+\w\.dev\.vorder.nd':
    - match: pcre
    - nd.vorder.api.dev

## nd-vseller-web
  'web\d+\w\.dev\.vseller.nd':
    - match: pcre
    - nd.vseller.web.dev

## nd-shipping-batch
  'batch\d+\w\.dev\.shipping.nd':
    - match: pcre
    - nd.shipping.batch.dev


## nd-producthistory-api
  'api\d+\w\.dev\.product-history.nd':
    - match: pcre
    - nd.producthistory.api.dev

## nd-vboa-web
  'web\d+\w\.dev\.vboa.nd':
    - match: pcre
    - nd.vboa.web.dev

## nd-adminpayplace-web
  'web\d+\w\.dev\.admin.pg':
    - match: pcre
    - pg.adminpayplace.web.dev

## nd-partnerpayplace-web
  'web\d+\w\.dev\.partner.pg':
    - match: pcre
    - pg.partnerpayplace.web.dev

## nd-vboa-api
  'api\d+\w\.dev\.vboa.nd':
    - match: pcre
    - nd.vboa.api.dev

## nd-vseller-api
  'api\d+\w\.dev\.vseller.nd':
    - match: pcre
    - nd.vseller.api.dev

## nd-vcontent-batch
  'batch\d+\w\.dev\.vcontent.nd':
    - match: pcre
    - nd.vcontent.batch.dev
    - nd.vweblog.batch.dev

## nd-vmypage-api
  'api\d+\w\.dev\.vmypage.nd':
    - match: pcre
    - nd.vmypage.apitemp.dev

## nd-v-gateway
  'gateway\d+\w\.dev\.v.nd':
    - match: pcre
    - nd.v.gateway.dev

## nd-vapi-gateway
  'gateway\d+\w\.dev\.vapi.nd':
    - match: pcre
    - nd.vapi.gateway.dev

## nd-vfront-api
  'api\d+\w\.dev\.vfront.nd':
    - match: pcre
    - nd.vfront.api.dev

## nd-vfront-web
  'web\d+\w\.dev\.vfront.nd':
    - match: pcre
    - nd.vfront.web.dev

## nd-vcontent-api
  'api\d+\w\.dev\.vcontent.nd':
    - match: pcre
    - nd.vcontent.api.dev

## nd-vcms-api
  'api\d+\w\.dev\.vcms.nd':
    - match: pcre
    - nd.vcms.api.dev

## nd-vcms-web
  'web\d+\w\.dev\.vcms.nd':
    - match: pcre
    - nd.vcms.web.dev

## nd-vapp-api
  'api\d+\w\.dev\.vapp.nd':
    - match: pcre
    - nd.vapp.api.dev

## nd-wpush-api
  'api\d+\w\.dev\.wpush.nd':
    - match: pcre
    - nd.wpush.api.dev

## nd-relay-api
  'api\d+\w\.dev\.relay.nd':
    - match: pcre
    - nd.relay.api.appjar

## nd-wmember-api
  'api\d+\w\.dev\.wmember.nd':
    - match: pcre
    - nd.wmember.api.dev

## nd-specialprice-api
  'api\d+\w\.dev\.specialprice.nd':
    - match: pcre
    - nd.specialprice.api.dev

## nd-wbenefit-api
  'api\d+\w\.dev\.wbenefit.nd':
    - match: pcre
    - nd.wbenefit.api.dev

## nd-wbenefitcalculator-app
  'calculator\d+\w\.dev\.wbenefit.nd':
    - match: pcre
    - nd.wbenefit.calculator.dev

## nd-twating-web
  'web\d+\w\.dev\.twaiting.nd':
    - match: pcre
    - nd.twaiting.web.dev

## nd-pointsaving-api
  'api\d+\w\.dev\.pointsaving.nd':
    - match: pcre
    - nd.pointsaving.api.dev

## nd-mart-api
  'api\d+\w\.dev\.mart.nd':
    - match: pcre
    - nd.mart.api.dev

## nd-lwuser-api
  'api\d+\w\.dev\.lwuser.nd':
    - match: pcre
    - nd.lwuser.api.dev

## wmp-sessioncontrol-api
  'api\d+\w\.dev\.sessioncontrol.wmp':
    - match: pcre
    - wmp.sessioncontrol.api.dev

##nd-couponsearch
  'app\d+\w\.dev\.coupontarget\.nd\.':
    - match: pcre
    - nd.coupontarget.batch.dev

  'app\d+\w\.dev\.couponupdate\.nd\.':
    - match: pcre
    - nd.couponupdate.batch.dev

##nd-ticketflexible-api
  'api\d+\w\.dev\.ticketflexible.nd':
    - match: pcre
    - nd.ticketflexible.api.dev

##nd-ticketservice-api
  'api\d+\w\.dev\.ticketservice.nd':
    - match: pcre
    - nd.ticketservice.api.dev

## nd-logrecord-api
  'api\d+\w\.dev\.logrecord.nd':
    - match: pcre
    - nd.logrecord.api.dev

## nd-wsupport-api
  'api\d+\w\.dev\.wsupport.nd':
    - match: pcre
    - nd.wsupport.api.dev

## nd-settlesupport-api
  'api\d+\w\.dev\.settlesupport.nd':
    - match: pcre
    - nd.settlesupport.api.dev

## nd-settlesupport-batch
  'batch\d+\w\.dev\.settlesupport.nd':
    - match: pcre
    - nd.settlesupport.batch.dev

##nd-ticketdelivery-gw
  'gateway\d+\w\.dev\.ticketdelivery.nd':
    - match: pcre
    - nd.ticketdelivery.gw.dev

##nd-ticketservice-config
  'config\d+\w\.dev\.ticketservice.nd':
    - match: pcre
    - nd.ticketservice.config.dev

##nd-ticketinternal-api
  'api\d+\w\.dev\.ticketinternal.nd':
    - match: pcre
    - nd.ticketinternal.api.dev

##nd-ticketexternal-api
  'api\d+\w\.dev\.ticketexternal.nd':
    - match: pcre
    - nd.ticketexternal.api.dev

##nd-ticketmessage-api
  'api\d+\w\.dev\.ticketmessage.nd':
    - match: pcre
    - nd.ticketmessage.api.dev

##nd-ticketbatch-api
  'api\d+\w\.dev\.ticketbatch.nd':
    - match: pcre
    - nd.ticketbatch.api.dev

##wmp-tvendor-api
  'api\d+\w\.dev\.tvendor.wmp':
    - match: pcre
    - wmp.tvendor.api.dev

##wmp-tourcoupon-batch
  'batch\d+\w\.dev\.tourcoupon\.nd':
    - match: pcre
    - wmp.tourcoupon.batch.dev

##nd-frontpartner-api
  'api\d+\w\.dev\.frontpartner.nd':
    - match: pcre
    - nd.frontpartner.api.dev

## nd-paymentalarm-api
  'api\d+\w\.dev\.paymentalarm.nd':
    - match: pcre
    - nd.paymentalarm.api.dev

##nd-ocrjudge-api
  'api\d+\w\.dev.ocrjudge.nd':
    - match: pcre
    - nd.ocrjudge.api.dev

##nd-ocrinspect-api
  'api\d+\w\.dev.ocrinspect.nd':
    - match: pcre
    - nd.ocrinspect.api.dev

## nd-greendeploy-app
  'app\d+\w\.dev\.greendeploy.nd':
    - match: pcre
    - nd.greendeploy.app.dev

  'web\d+\w\.dev\.greendeploy.nd':
    - match: pcre
    - nd.greendeploy.app.dev

## nd-spass-api
  'api\d+\w\.dev\.spass.nd':
    - match: pcre
    - nd.spass.api.dev

## nd-globalwms-web
  'web\d+\w\.dev\.globalwms.nd':
    - match: pcre
    - nd.globalwms.web.dev

## nd-promotioncomper-api
  'api\d+\w\.dev\.promotioncomper.nd':
    - match: pcre
    - nd.promotioncomper.api.dev

## nd-promotionentry-api
  'api\d+\w\.dev\.promotionentry.nd':
    - match: pcre
    - nd.promotionentry.api.dev

## nd-dealsupport-api
  'api\d+\w\.dev\.dealsupport.nd':
    - match: pcre
    - nd.dealsupport.api.dev

## nd-dealsupport-batch
  'batch\d+\w\.dev\.dealsupport.nd':
    - match: pcre
    - nd.dealsupport.batch.dev

## liveorder
  'api\d+\w\.dev\.liveorderlist.nd':
    - match: pcre
    - nd.liveorderlist.api.dev

## orderlistcomposite
  'api\d+\w\.dev\.orderlistcomposite.nd':
    - match: pcre
    - nd.orderlistcomposite.api.dev

## nd-backoffice-gateway
  'gateway\d+\w\.dev\.backoffice\.nd':
    - match: pcre
    - nd.backoffice.gateway.dev

## nd-internal-gateway
  'gateway\d+\w\.dev\.internal\.nd':
    - match: pcre
    - nd.internal.gateway.dev

## t-img
  'api01a\.dev\.tupload.wmp':
    - match: pcre
    - wmp.tupload.web.dev

  'web\d+[a-z]\.dev\.wticket\.wmp':
    - match: pcre
    - wmp.wticket.web.dev

  'app\d+[a-z]\.dev\.wticket\.wmp':
    - match: pcre
    - wmp.wticket.app.dev

  'api\d+[a-z]\.dev\.wticket\.wmp':
    - match: pcre
    - wmp.wticket.api.dev

  'publish\d+[a-z]\.dev\.ticket\.wmp':
    - match: pcre
    - wmp.ticket.publish.dev

  'web\d+[a-z]\.dev\.taffiliate\.wmp':
    - match: pcre
    - wmp.taffiliate.web.dev

  'web\d+[a-z]\.dev\.ticket\.wmp':
    - match: pcre
    - wmp.ticket.web.dev

  'web\d+[a-z]\.dev\.mticket\.wmp':
    - match: pcre
    - wmp.mticket.web.dev

  'api\d+[a-z]\.dev\.ticket\.wmp':
    - match: pcre
    - wmp.ticket.api.dev

  'batch\d+[a-z]\.dev\.ticket\.wmp':
    - match: pcre
    - wmp.ticket.batch.dev

  'web\d+[a-z]\.dev\.onestop\.wmp':
    - match: pcre
    - wmp.onestop.web.dev

  'app\d+[a-z]\.dev\.onestop\.wmp':
    - match: pcre
    - wmp.onestop.app.dev

  'api\d+[a-z]\.dev\.onestop\.wmp':
    - match: pcre
    - wmp.onestop.api.dev

  'web\d+[a-z]\.dev\.tadmin\.wmp':
    - match: pcre
    - wmp.tadmin.web.dev

  'web\d+[a-z]\.dev\.tpartner\.wmp':
    - match: pcre
    - wmp.tpartner.web.dev

## epes
  'api\d+[a-z]\.dev\.epes\.nd':
    - match: pcre
    - nd.epes.api.dev

  'web\d+[a-z]\.dev\.epes\.nd':
    - match: pcre
    - nd.epes.web.dev

  'api01a.dev.review.internal.example.org':
    - review.dev

  'api\d+[a-z]\.dev\.escrowext\.nd':
    - match: pcre
    - nd.escrowext.api.dev

  'batch\d+[a-z]+\.dev\.rms.nd':
    - match: pcre
    - nd.rms.batch.dev

# nd dev migration
  'web\d+[a-z]\.dev\.front\.nd':
    - match: pcre
    - nd.front.web.dev

  'web\d+[a-z]\.dev\.mobile\.nd':
    - match: pcre
    - nd.mobile.web.dev

  'web\d+[a-z]\.dev\.escrow\.nd':
    - match: pcre
    - nd.escrow.web.dev

  'web\d+[a-z]\.dev\.escrow-mobile\.nd':
    - match: pcre
    - nd.escrowmobile.web.dev

  'web\d+[a-z]\.dev\.static\.nd':
    - match: pcre
    - nd.static.web.dev

  'web\d+[a-z]\.dev\.shortcut\.nd':
    - match: pcre
    - nd.shortcut.web.dev2

  'api\d+[a-z].\dev\.prerender.nd':
    - match: pcre
    - nd.prerender.api.dev

  # nd-upload-api
  'api\d+\w\.dev\.upload\.nd':
    - match: pcre
    - nd.upload.api.appjar

  'api\d+[a-z]\.dev\.review\.nd':
    - match: pcre
    - nd.review.api.dev

  'web\d+[a-z]\.dev\.partner\.nd':
    - match: pcre
    - nd.partner.web.dev

  'web\d+[a-z]\.dev\.admin\.nd':
    - match: pcre
    - nd.admin.web.dev

  'web\d+[a-z]\.dev\.rms\.nd':
    - match: pcre
    - nd.rms.web.dev

  'api\d+[a-z]\.dev\.shortcut\.nd':
    - match: pcre
    - nd.shortcut.api.dev

  'api\d+[a-z]\.dev\.user\.nd':
    - match: pcre
    - nd.user.api.dev

  'api\d+[a-z]\.dev\.assist\.nd':
    - match: pcre
    - nd.assist.api.dev

  'api\d+[a-z]\.dev\.deal\.nd':
    - match: pcre
    - nd.deal.api.appjar

  'api\d+[a-z]\.dev\.fdeal\.nd':
    - match: pcre
    - nd.fdeal.api.dev

  'api\d+[a-z]\.dev\.front\.nd':
    - match: pcre
    - nd.front.api.dev

  'api\d+[a-z]\.dev\.escrow\.nd':
    - match: pcre
    - nd.escrow.api.dev

  'api\d+\w\.dev\.escrowadmin\.nd':
    - match: pcre
    - nd.escrowadmin.api.dev

  'api\d+[a-z]\.dev\.payment\.nd':
    - match: pcre
    - nd.payment.api.dev

  'api\d+[a-z]\.dev\.shipping\.nd':
    - match: pcre
    - nd.shipping.api.dev

  'api\d+[a-z]\.dev\.delivery\.nd':
    - match: pcre
    - nd.delivery.api.dev

  'api\d+[a-z]\.dev\.admin\.nd':
    - match: pcre
    - nd.admin.api.dev

  'api\d+[a-z]\.dev\.partner\.nd':
    - match: pcre
    - nd.partner.api.dev

  'api\d+[a-z]\.dev\.board\.nd':
    - match: pcre
    - nd.board.api.dev

  'api\d+\w\.dev\.promotion\.nd':
    - match: pcre
    - nd.promotion.api.dev

  'api\d+[a-z]\.dev\.settle\.nd':
    - match: pcre
    - nd.settle.api.dev

  'api\d+[a-z]\.dev\.cryptokey\.nd':
    - match: pcre
    - nd.cryptokey.api.dev

  'api\d+[a-z]\.dev\.mail\.nd':
    - match: pcre
    - nd.mail.api.dev

  'api\d+[a-z]\.dev\.message\.nd':
    - match: pcre
    - nd.message.api.dev

  'api\d+[a-z]\.dev\.config\.nd':
    - match: pcre
    - nd.config.api.dev

  'api\d+[a-z]\.dev\.sap\.nd':
    - match: pcre
    - nd.sap.api.dev

  'api\d+[a-z]\.dev\.coupon\.nd':
    - match: pcre
    - nd.coupon.api.dev
    - tomcat.8570

  'api\d+[a-z]\.dev\.w\.nd':
    - match: pcre
    - nd.w.api.dev

  'api\d+[a-z]+\.dev\.authority.nd':
    - match: pcre
    - nd.authority.api.dev

## tupload-api
  'api\d+[a-z]+\.dev\.tupload.wmp':
    - match: pcre
    - wmp.tupload.api.dev

## tcrypto-api
  'api\d+[a-z]+\.dev\.tcryptokey.wmp':
    - match: pcre
    - wmp.tcryptokey.api.dev

## culture gateway
  'gw\d+[a-z]\.dev\.culture.nd':
    - match: pcre
    - nd.culture.gw.dev

## wmp-partneralarm-batch
  'batch\d+[a-z]\.dev\.partneralarm\.wmp':
    - match: pcre
    - wmp.partneralarm.batch.dev

## ipp-dev
  'app\d+[ab]\.dev\.ipp\.nd':
    - match: pcre
    - nd.ipp.app.dev
    - nd.prerender.api.dev

## wmp-rcmdad-api
  'srch-api\d+[a-z]\.dev\.rcmdad\.wmp':
    - match: pcre
    - wmp.rcmdad.api.dev

## coupon-issuer ( legacy coupon-api )
  'issuer\d+[a-z]\.dev\.coupon\.wmp':
    - match: pcre
    - wmp.coupon.issuer.dev

## wpay-yellow-api
  'api\d+[a-z]\.dev\.yellow\.wpay':
    - match: pcre
    - wpay.yellow.api.dev

## wpay-yellow-redis
  'redis\d+[a-z]\.dev\.yellow\.wpay':
    - match: pcre
    - wpay.yellow.redis.dev

## nd-mypage-api
  'api\d+[a-z]\.dev\.mypage\.nd':
    - match: pcre
    - nd.mypage.api.dev

## nd-listingsearch-api
  'api\d+[a-z]\.dev\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.api.dev
    - nd.listingsearch.engine.dev

## nd-listingsearch-engine
  'engine\d+[a-z]\.dev\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.engine.dev

## nd-listingsearch-index
  'index\d+[a-z]\.dev\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.engine.dev
    - wmp.fashion.indexer.dev
    - wmp.fashion.indexercmswsin.dev
    - nd.catalog.batch.dev
    - nd.search.batch.dev

## nd-listingsearch-batch
  'batch\d+\w\.dev\.listingsearch\.nd':
    - match: pcre
    - nd.listingsearch.engine.dev

## nd-totalsearch-api
  'api\d+[a-z]\.dev\.totalsearch\.nd':
    - match: pcre
    - nd.totalsearch.api.dev

## nd-totalsearch-engine
  'engine\d+[a-z]\.dev\.totalsearch\.nd':
    - match: pcre
    - nd.totalsearch.engine.dev

## nd-totalsearch-index
  'index\d+[a-z]\.dev\.totalsearch\.nd':
    - match: pcre
    - nd.totalsearch.engine.dev

## nd-searchaddr-api
  'api\d+[a-z]\.dev\.searchaddr\.nd':
    - match: pcre
    - nd.searchaddr.api.dev

## nd-msearch-web
  'web\d+[a-z]\.dev\.msearch\.nd':
    - match: pcre
    - nd.msearch.web.dev

## nd-search-web
  'web\d+[a-z]\.dev\.search\.nd':
    - match: pcre
    - nd.search.web.dev

## nd-specialsearch-api
  'api\d{2}[a-z]\.dev\.specialsearch\.nd':
    - match: pcre
    - nd.specialsearch.api.dev
    - tomcat.8570

## wmp-sa-web
  'web\d+[a-z]\.dev\.sa\.wmp':
    - match: pcre
    - wmp.sa.web.dev

## wmp-wmars-api
  'api\d+[a-z]\.dev\.wmars\.wmp':
    - match: pcre
    - wmp.wmars.api.dev

## nd-front-app-api
  'app\d+[a-z]\.dev\.front\.nd':
    - match: pcre
    - nd.front.app.dev

## nd-appext-api
  'app\d+[a-z]\.dev\.ext\.nd':
    - match: pcre
    - nd.appext.app.dev

  'api01a.dev.dealcoupon.internal.example.org':
    - deal-coupon-api.dev
    - deal-coupon-batch.dev

## static web
  'api01a.dev.dep.internal.example.org':
    - wmp.dep.api.dev

  'web\d+\.dev\.static.wmp':
    - match: pcre
    - static-web.dev

## POINT
  'gw01a.dev.point.internal.example.org':
    - wmp.point.gw.dev

# promotion
  'web01a.dev.promotion.internal.example.org':
    - promotion-web.dev
    - promotion-proxy.dev

  'gw-api01a.dev.promotion.internal.example.org':
    - promotion-gw.dev

  'member-api01a.dev.promotion.internal.example.org':
    - promotion-member.dev

  'composite-api01a.dev.promotion.internal.example.org':
    - promotion-composite.dev

  'sitemanage-api01a.dev.promotion.internal.example.org':
    - promotion-sitemanage.dev

  'config-api01a.dev.promotion.internal.example.org':
    - promotion-config.dev

  'deal-except-api01a.dev.promotion.internal.example.org':
    - promotion-deal-except.dev
    - promotion-proxy-deal-except.dev

  'api\d+a\.dev.dealexcept\.wmp':
    - match: pcre
    - deal-except
    - deal-except.dev

  'cache-batch01.dev.front.wmp':
    - front-cache-batch.dev

  'cache-batch01a.dev.front.internal.example.org':
    - front-cache-batch.dev

  'cache-api01.dev.front.wmp':
    - front-cache-api.dev
    - front-cache-proxy

## front-cache-api
  'cache-api\d+[a-z]\.dev\.front\.wmp':
    - match: pcre
    - front.cache.api.dev

  'api01a.dev.paycenter-gw.internal.example.org':
    - paycenter-gw-api.dev

  'app\d+\.dev\.search\.wmp':
    - match: pcre
    - listing-search.api.dev
    - listing-search.indexer.dev-jar
    - listing-search.indexer.dev-script

# old point-pai/batch
  'api\d+\.dev\.point\.wmp':
    - match: pcre
    - point-api.dev
    - point-batch.dev
    - wmp.point.gw.dev

# new point-api
  'api\d+\w\.dev\.point\.nd':
    - match: pcre
    - nd.point.api.dev

# new point-job
  'job\d+\w\.dev\.point\.nd':
    - match: pcre
    - nd.point.job.dev

  'gw\d+\.dev\.newbiz.wmp':
    - match: pcre
    - newbiz-gw.dev

  'ext-api\d+\.dev\.member.wmp':
    - match: pcre
    - ext-member-api.dev

  'web\d+a\.dev\.ad\.wmp':
    - match: pcre
    - ad.web.dev

  'api\d+a\.dev\.ad\.wmp':
    - match: pcre
    - ad.api.dev

## ad-clickConsumer-batch
  'consumer\d+\w\.dev\.click\.nd':
    - match: pcre
    - ad.clickConsumer.batch.dev

## ad-viewConsumer-batch
  'consumer\d+\w\.dev\.view\.nd':
    - match: pcre
    - ad.viewConsumer.batch.dev

## da-clickConsumer-batch
  'consumer\d+\w\.dev\.daclick\.nd':
    - match: pcre
    - ad.daclickConsumer.batch.dev

## da-viewConsumer-batch
  'consumer\d+\w\.dev\.daview\.nd':
    - match: pcre
    - ad.daviewConsumer.batch.dev

########################################################
# wmp ad system - devqa zone
#
  'access-api\d+[a-z]\.dev\.adcenter\.wmp':
    - match: pcre
    - ad.access.api.dev

  'adcenter-api\d+a\.dev\.ad\.wmp':
    - match: pcre
    - ad.api.dev

  'adcenter-web\d+a\.dev\.ad\.wmp':
    - match: pcre
    - ad.admin.dev

  'adcenter\d+\w\.dev\.search\.wmp':
    - match: pcre
    - ad.search.gw.dev
    - ad.internal.api.dev

  'adcenter-api\d+\w\.dev\.search\.wmp':
    - match: pcre
    - ad.search.api.dev

  'web\d+[a-z]\.dev\.hiddenprice\.wmp':
    - match: pcre
    - wmp.hiddenprice.web.dev

  'api\d+[a-z]\.dev\.sdg\.wmp':
    - match: pcre
    - wmp.sdg.api.dev

  'api01a.dev.fdealsearch.internal.example.org':
    - wmp.search.api.dev
    - wmp.search.address.dev
    - wmp.search.module.dev
    - wmp.search.autocomplete.dev

## etc

  'api01a.dev.static.internal.example.org':
    - static-web.dev

## tomcat

  'api\d+[a-z]\.dev\.extservice\.nd':
    - match: pcre
    - nd.extservice.api.dev

  'api\d+[a-z]\.dev\.benefit\.nd':
    - match: pcre
    - nd.benefit.api.dev

## nd-spass-api
  'api\d+\w\.qa\.spass.nd':
    - match: pcre
    - nd.spass.api.dev

## wmp-liveinfo-api
  'api\d+[a-z]\.dev\.liveinfo\.wmp':
    - match: pcre
    - wmp.liveinfo.api.dev
    - tomcat.liveinfo


## nd-edge-api
  'api\d+[a-z]\.dev\.edge\.nd':
    - match: pcre
    - nd.edge.api.dev

## nd-material-api
  'api\d+[a-z]\.dev\.material\.nd':
    - match: pcre
    - nd.material.api.dev

## nd-app-api
  'api\d+[a-z]\.dev\.app\.nd':
    - match: pcre
    - nd.app.api.dev

## nd-exauth-api
  'api\d+[a-z]\.dev\.exauth\.nd':
    - match: pcre
    - nd.exauth.api.dev

## out-settle-api
  'api\d+[a-z]\.dev\.outsettle\.nd':
    - match: pcre
    - nd.outsettle.api.dev

  'api01a.dev.dealsearch.internal.example.org':
    - nd.dealsearch.api.dev

  'web01a.dev.zipkin.internal.example.org':
    - nd.zipkin.web.dev

  'web\d+\.dev\.static\.nd\.wmp':
    - match: pcre
    - nd.static.web.dev

  'api01a.dev.wms.internal.example.org':
    - nd.wms.api.dev

  'user-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.user.api.dev

  'front-web\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.front.web.dev

  'escrow-web\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.escrow.web.dev

  'escrow-mobile-web\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.escrowmobile.web.dev

  'mobile-web\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.mobile.web.dev

  'partner-web\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.partner.web.dev

  'assist-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.assist.api.dev

  'fdeal-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.fdeal.api.dev

  'escrow-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.escrow.api.dev

  'payment-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.payment.api.dev

  'escrow-batch\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.escrow.batch.dev

  'shipping-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.shipping.api.dev

  'delivery-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.delivery.api.dev

  'deal-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.deal.api.dev

  'deal-batch\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.deal.batch.dev

  'review-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.review.api.dev

  'admin-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.admin.api.dev

  'partner-api\d+\.dev\.nd\.wmp':
    - match: pcre
    #- nd-partner-api
    - nd.partner.api.dev

  'upload-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.upload.api.dev
    - nd.view.web.dev

  'shipping-batch\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.shipping.batch.dev

  'settle-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.settle.api.dev

  'mail-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.mail.api.dev

  'cryptokey-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.cryptokey.api.dev

  'message-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.message.api.dev

  'config-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.config.api.dev

  'sap-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.sap.api.dev

  'shortcut-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.shortcut.api.dev

  'shortcut-web\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.shortcut.web.dev

  'w-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.w.api.dev

## batch
  'job\d+[a-z]\.dev.batch.nd':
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
    - nd.benefit.batch.dev
    - nd.wdisplay.batch.dev
    - nd.internalsearch.batch.dev
    - nd.delivery.batch.dev


  'batch0\da.dev.product.nd':
    - match: pcre
    - nd.product.batch.dev

  'batch01a.dev.ocrinspect.nd':
    - match: pcre
    - nd.ocrinspect.batch.dev

  'batch01a.dev.payment.nd':
    - match: pcre
    - nd.payment.batch.dev

  'batch\d+\w.dev.categorysearch.nd':
    - match: pcre
    - nd.categorysearch.batch.dev

  'web\d+a.dev.waffiliate.nd':
    - match: pcre
    - nd.waffiliate.web.dev

  'api\d+a.dev.facebook.nd':
    - match: pcre
    - nd.facebook.api.dev

  'api\d+a.dev.gw.nd':
    - match: pcre
    - nd.gw.api.dev


  'prerender-api\d+\.dev\.nd\.wmp':
    - match: pcre
    - nd.prerender.api.dev

  'web01.dev.admin.internal.example.org':
    - nd.admin.web.dev

  'batch\d+[a-z]\.dev\.datasync\.nd\.':
    - match: pcre
    - nd.datasync.batch.dev

  'api01a.dev.search.internal.example.org':
    - nd.search.api.dev

  'api01a.dev.paydoc.internal.example.org':
    - nd.paydoc.api.dev

  'oms01a.dev.escrow.internal.example.org':
    - nd.escrow.oms.dev

  'app01a.dev.escrow.internal.example.org':
    - nd.escrow.app.dev

## w-gateway-management
  'web\d+\w\.dev\.wgateway\.nd':
    - match: pcre
    - nd.wgwmanage.web.dev

  'preweb\d+\w\.dev\.wgateway\.nd':
    - match: pcre
    - nd.wgwmanagepredev.web.dev

###############################################
# ND_dev_qa

  'web\d+[a-z]\.dev\.nd\.wmp':
    - match: pcre
    - nd.front.web.dev


###############################################
# chat

  'api01.dev.chat.internal.example.org':
    - chat.api

  'cs-api01.dev.chat.internal.example.org':
    - chat.manager

  'web01.dev.chat.internal.example.org':
    - chat.web

  'agent01.dev.chat.internal.example.org':
    - chat.agent

  'api01.dev.members.internal.example.org':
    - members.api.dev

  'web01.dev.members.internal.example.org':
    - members.web.dev

  'deal-api\d+\.dev.seller.wmp':
    - match: pcre
    - seller.deal-api.dev

  'composite-api\d+\.dev.apigw.example.internal':
    - match: pcre
    - composite-api.dev

# telmetmart
  'web\d+[a-z]*\.dev.front.telemart':
    - match: pcre
    - telemart.front.web.dev

  'api\d+[a-z]*\.dev.batch.telemart':
    - match: pcre
    - telemart.batch.api.dev

### not prod
  'wpay01.dev.internal.example.org':
    - gagamel-front-web.dev

  'app01a.dev.aml.internal.example.org':
    - nd.aml.dev

## W-MIND
  'api\d+[a-z]*\.dev.logreceiver.nd':
    - match: pcre
    - wmp.logm.kcollector.dev

  'job\d+[a-z]*\.dev.batchcluster.nd':
    - match: pcre
    - wmp.logm.kafkatobq.dev

## group-recruit-admin
  'vm48-was.internal.example.org':
    - match: pcre
    - group.recruit.admin.dev

## group-recruit-api
  'vm49-db.internal.example.org':
    - match: pcre
    - group.recruit.api.dev

## group-recruit-front group-recruit-batch
  'vm44-was-test.internal.example.org':
    - match: pcre
    - group.recruit.front.dev
    - group.recruit.batch.dev

## group-evaluation-admin
  'vm51-was.internal.example.org':
    - match: pcre
    - group.evaluation.admin.dev
    - group.inquiry.admin.dev

## wpay-pointjob-batch
  'job01a.dev.pointwpay.nd':
    - match: pcre
    - wpay.pointjob.batch.dev

## ad-log-collector
  'collector01a.dev.adlog.internal.example.org':
    - match: pcre
    - ad.log.collector.dev

## nd-benefit-coupon-batch
  'app01a.dev.benefitcouponbatch.nd':
    - match: pcre
    - nd.benefitcoupon.batch.dev

