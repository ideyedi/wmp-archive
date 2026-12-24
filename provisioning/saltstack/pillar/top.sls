base:
  '*':
    - ubic
    - wmp
    - wildfly
    - collectd
    - nginx
    - nscd
    - ldap
    - pem

  '^db':
    - match: pcre
    - db.fixed_pkgs


## nd-sysecho-web
  'web\d+\w\.sysecho\.nd':
    - match: pcre
    - nd.sysecho.web.dev
    - nd.sysecho.web.prod

## nd-sysecho-web
  'web\d+\w\.dev\.sysecho\.nd':
    - match: pcre
    - nd.sysecho.web.dev

## nd-promotioncomper-api
  'api\d+\w\.promotioncomper.nd':
    - match: pcre
    - nd.promotioncomper.api.dev
    - nd.promotioncomper.api.prod

## nd-promotionentry-api
  'api\d+\w\.promotionentry.nd':
    - match: pcre
    - nd.promotionentry.api.dev
    - nd.promotionentry.api.prod

## nd-logrecord-api
  'api\d+\w\.logrecord.nd':
    - match: pcre
    - nd.logrecord.api.dev
    - nd.logrecord.api.prod

## nd-logrecord-api
  'api\d+\w\.stg\.logrecord.nd':
    - match: pcre
    - nd.logrecord.api.dev

## nd-logrecord-api
  'api\d+\w\.qa\.logrecord.nd':
    - match: pcre
    - nd.logrecord.api.dev

  'app\d+\w\.dev\.couponexist\.nd\.':
    - match: pcre
    - nd.couponexist.app.dev

  'app\d+\w\.qa\.couponexist\.nd\.':
    - match: pcre
    - nd.couponexist.app.qa

  'app\d+\w\.stg\.couponexist\.nd\.':
    - match: pcre
    - nd.couponexist.app.stg

  'app\d+\w\.couponexist\.nd\.':
    - match: pcre
    - nd.couponexist.app.prod

## cluture global ticket
  'api\d+\w\.wticketgm\.nd\.':
    - match: pcre
    - wmp.wticketgm.api.dev
    - wmp.wticketgm.api.prod

  'web\d+\w\.wticketgfront\.nd\.':
    - match: pcre
    - wmp.wticketgfront.web.dev
    - wmp.wticketgfront.web.prod

  'api\d+\w\.wticketgfront\.nd\.':
    - match: pcre
    - wmp.wticketgfront.api.dev
    - wmp.wticketgfront.api.prod

  'web\d+\w\.wticketgonestop\.nd\.':
    - match: pcre
    - wmp.wticketgonestop.web.dev
    - wmp.wticketgonestop.web.prod

  'api\d+\w\.wticketgonestop\.nd\.':
    - match: pcre
    - wmp.wticketgonestop.api.dev
    - wmp.wticketgonestop.api.prod

  'log\d+\w\.wticket\.nd\.':
    - match: pcre
    - wmp.wticket.log.dev
    - wmp.wticket.log.prod

  'api\d+\w\.stg\.wticketgm\.nd\.':
    - match: pcre
    - wmp.wticketgm.api.dev

  'web\d+\w\.stg\.wticketgfront\.nd\.':
    - match: pcre
    - wmp.wticketgfront.web.dev

  'api\d+\w\.stg\.wticketgfront\.nd\.':
    - match: pcre
    - wmp.wticketgfront.api.dev

  'web\d+\w\.stg\.wticketgonestop\.nd\.':
    - match: pcre
    - wmp.wticketgonestop.web.dev

  'api\d+\w\.stg\.wticketgonestop\.nd\.':
    - match: pcre
    - wmp.wticketgonestop.api.dev

  'log\d+\w\.stg\.wticket\.nd\.':
    - match: pcre
    - wmp.wticket.log.dev

  'api\d+\w\.qa\.wticketgm\.nd\.':
    - match: pcre
    - wmp.wticketgm.api.dev

  'web\d+\w\.qa\.wticketgfront\.nd\.':
    - match: pcre
    - wmp.wticketgfront.web.dev

  'api\d+\w\.qa\.wticketgfront\.nd\.':
    - match: pcre
    - wmp.wticketgfront.api.dev

  'web\d+\w\.qa\.wticketgonestop\.nd\.':
    - match: pcre
    - wmp.wticketgonestop.web.dev

  'api\d+\w\.qa\.wticketgonestop\.nd\.':
    - match: pcre
    - wmp.wticketgonestop.api.dev

  'log\d+\w\.qa\.wticket\.nd\.':
    - match: pcre
    - wmp.wticket.log.dev

  'api\d+\w\.dev\.wticketgm\.nd\.':
    - match: pcre
    - wmp.wticketgm.api.dev

  'web\d+\w\.dev\.wticketgfront\.nd\.':
    - match: pcre
    - wmp.wticketgfront.web.dev

  'api\d+\w\.dev\.wticketgfront\.nd\.':
    - match: pcre
    - wmp.wticketgfront.api.dev

  'web\d+\w\.dev\.wticketgonestop\.nd\.':
    - match: pcre
    - wmp.wticketgonestop.web.dev

  'api\d+\w\.dev\.wticketgonestop\.nd\.':
    - match: pcre
    - wmp.wticketgonestop.api.dev

  'log\d+\w\.dev\.wticket\.nd\.':
    - match: pcre
    - wmp.wticket.log.dev

  'api\d+\w\.dev\.categorysearch\.nd\.':
    - match: pcre
    - nd.categorysearch.api.dev

  'api\d+\w\.qa\.categorysearch\.nd\.':
    - match: pcre
    - nd.categorysearch.api.dev

  'api\d+\w\.stg\.categorysearch\.nd\.':
    - match: pcre
    - nd.categorysearch.api.dev

  'api\d+\w\.dev\.listingsimulation\.nd\.':
    - match: pcre
    - nd.listingsimulation.api.dev

  'api\d+\w\.qa\.listingsimulation\.nd\.':
    - match: pcre
    - nd.listingsimulation.api.dev

  'web\d+\w\.stg\.gaia\.nd\.':
    - match: pcre
    - nd.gaia.web.dev

  'app\d+\w\.dev\.couponlowpricetarget\.nd\.':
    - match: pcre
    - nd.couponlowprice.app.dev

  'app\d+\w\.qa\.couponlowpricetarget\.nd\.':
    - match: pcre
    - nd.couponlowprice.app.dev

  'app\d+\w\.stg\.couponlowpricetarget\.nd\.':
    - match: pcre
    - nd.couponlowprice.app.dev

  'app\d+\w\.couponlowpricetarget\.nd\.':
    - match: pcre
    - nd.couponlowprice.app.dev

  'app\d+\w\.dev\.couponlowpriceupdate\.nd\.':
    - match: pcre
    - nd.couponlowpriceupdate.app.dev

  'app\d+\w\.qa\.couponlowpriceupdate\.nd\.':
    - match: pcre
    - nd.couponlowpriceupdate.app.dev

  'app\d+\w\.stg\.couponlowpriceupdate\.nd\.':
    - match: pcre
    - nd.couponlowpriceupdate.app.dev

  'app\d+\w\.couponlowpriceupdate\.nd\.':
    - match: pcre
    - nd.couponlowpriceupdate.app.dev

  'app\d+\w\.dev\.discountsearchtarget\.nd\.':
    - match: pcre
    - nd.discountsearchtarget.app.dev

  'app\d+\w\.qa\.discountsearchtarget\.nd\.':
    - match: pcre
    - nd.discountsearchtarget.app.dev

  'app\d+\w\.stg\.discountsearchtarget\.nd\.':
    - match: pcre
    - nd.discountsearchtarget.app.dev

  'app\d+\w\.discountsearchtarget\.nd\.':
    - match: pcre
    - nd.discountsearchtarget.app.dev

  'app\d+\w\.dev\.discountsearchupdate\.nd\.':
    - match: pcre
    - nd.discountsearchupdate.app.dev

  'app\d+\w\.qa\.discountsearchupdate\.nd\.':
    - match: pcre
    - nd.discountsearchupdate.app.dev

  'app\d+\w\.stg\.discountsearchupdate\.nd\.':
    - match: pcre
    - nd.discountsearchupdate.app.dev

  'app\d+\w\.discountsearchupdate\.nd\.':
    - match: pcre
    - nd.discountsearchupdate.app.dev

  'app\d+\w\.dev\.benefitmasterhandler\.nd\.':
    - match: pcre
    - nd.benefitmasterhandler.app.dev

  'app\d+\w\.qa\.benefitmasterhandler\.nd\.':
    - match: pcre
    - nd.benefitmasterhandler.app.dev

  'app\d+\w\.stg\.benefitmasterhandler\.nd\.':
    - match: pcre
    - nd.benefitmasterhandler.app.dev

  'app\d+\w\.benefitmasterhandler\.nd\.':
    - match: pcre
    - nd.benefitmasterhandler.app.dev
    - nd.benefitmasterhandler.app.prod

## nd woauth2 api
  'api\d+\w\.dev\.woauth2\.nd\.':
    - match: pcre
    - nd.woauth2.api.dev

  'api\d+\w\.qa\.woauth2\.nd\.':
    - match: pcre
    - nd.woauth2.api.dev

  'api\d+\w\.stg\.woauth2\.nd\.':
    - match: pcre
    - nd.woauth2.api.dev

  'api\d+\w\.woauth2\.nd\.':
    - match: pcre
    - nd.woauth2.api.dev
    - nd.woauth2.api.prod

## nd wabtest api
  'web\d+\w\.dev\.wabtest\.nd\.':
    - match: pcre
    - nd.wabtest.web.dev

  'web\d+\w\.qa\.wabtest\.nd\.':
    - match: pcre
    - nd.wabtest.web.dev

  'web\d+\w\.stg\.wabtest\.nd\.':
    - match: pcre
    - nd.wabtest.web.dev

  'web\d+\w\.wabtest\.nd\.':
    - match: pcre
    - nd.wabtest.web.dev
    - nd.wabtest.web.prod

  'web\d+\w\.dev\.wabtestpreprod\.nd\.':
    - match: pcre
    - nd.wabtestpreprod.web.dev

  'web\d+\w\.dev\.wabtestpredev\.nd\.':
    - match: pcre
    - nd.wabtestpredev.web.dev

## nd wgwapp api
  'api\d+\w\.dev\.wgwapp\.nd\.':
    - match: pcre
    - nd.wgwapp.api.dev

  'api\d+\w\.qa\.wgwapp\.nd\.':
    - match: pcre
    - nd.wgwapp.api.dev

  'api\d+\w\.stg\.wgwapp\.nd\.':
    - match: pcre
    - nd.wgwapp.api.dev

  'api\d+\w\.wgwapp\.nd\.':
    - match: pcre
    - nd.wgwapp.api.dev
    - nd.wgwapp.api.prod

## nd wgwfront api
  'api\d+\w\.dev\.wgwfront\.nd\.':
    - match: pcre
    - nd.wgwfront.api.dev

  'api\d+\w\.qa\.wgwfront\.nd\.':
    - match: pcre
    - nd.wgwfront.api.dev

  'api\d+\w\.stg\.wgwfront\.nd\.':
    - match: pcre
    - nd.wgwfront.api.dev

  'api\d+\w\.wgwfront\.nd\.':
    - match: pcre
    - nd.wgwfront.api.dev
    - nd.wgwfront.api.prod

## nd wgwappext api
  'api\d+\w\.dev\.wgwappext\.nd\.':
    - match: pcre
    - nd.wgwappext.api.dev

  'api\d+\w\.qa\.wgwappext\.nd\.':
    - match: pcre
    - nd.wgwappext.api.dev

  'api\d+\w\.stg\.wgwappext\.nd\.':
    - match: pcre
    - nd.wgwappext.api.dev

  'api\d+\w\.wgwappext\.nd\.':
    - match: pcre
    - nd.wgwappext.api.dev
    - nd.wgwappext.api.prod

## nd wgwmsearch api
  'api\d+\w\.dev\.wgwmsearch\.nd\.':
    - match: pcre
    - nd.wgwmsearch.api.dev

  'api\d+\w\.qa\.wgwmsearch\.nd\.':
    - match: pcre
    - nd.wgwmsearch.api.dev

  'api\d+\w\.stg\.wgwmsearch\.nd\.':
    - match: pcre
    - nd.wgwmsearch.api.dev

  'api\d+\w\.wgwmsearch\.nd\.':
    - match: pcre
    - nd.wgwmsearch.api.dev
    - nd.wgwmsearch.api.prod

## nd wgwsearch api
  'api\d+\w\.dev\.wgwsearch\.nd\.':
    - match: pcre
    - nd.wgwsearch.api.dev

  'api\d+\w\.qa\.wgwsearch\.nd\.':
    - match: pcre
    - nd.wgwsearch.api.dev

  'api\d+\w\.stg\.wgwsearch\.nd\.':
    - match: pcre
    - nd.wgwsearch.api.dev

  'api\d+\w\.wgwsearch\.nd\.':
    - match: pcre
    - nd.wgwsearch.api.dev
    - nd.wgwsearch.api.prod

## nd wgwmweb api
  'api\d+\w\.dev\.wgwmweb\.nd\.':
    - match: pcre
    - nd.wgwmweb.api.dev

  'api\d+\w\.qa\.wgwmweb\.nd\.':
    - match: pcre
    - nd.wgwmweb.api.dev

  'api\d+\w\.stg\.wgwmweb\.nd\.':
    - match: pcre
    - nd.wgwmweb.api.dev

  'api\d+\w\.wgwmweb\.nd\.':
    - match: pcre
    - nd.wgwmweb.api.dev
    - nd.wgwmweb.api.prod

## wpay order
  'web\d+\w\.dev\.wpayorder\.nd\.':
    - match: pcre
    - wpay.order.web.dev

## WPAY API
  'api\d+\w\.dev\.wpay\.wmp\.':
    - match: pcre
    - wpay-api.dev

## wpay-token
  'api\d+\w\.dev\.tokenwpay\.nd\.':
    - match: pcre
    - wpay.token.api.dev

  'api\d+\w\.qa\.tokenwpay\.nd\.':
    - match: pcre
    - wpay.token.api.dev

  'api\d+\w\.stg\.tokenwpay\.nd\.':
    - match: pcre
    - wpay.token.api.dev

  'api\d+\w\.tokenwpay\.nd\.':
    - match: pcre
    - wpay.token.api.dev
    - wpay.token.api.prod

## nd discount api
  'api\d+\w\.dev\.discount\.nd\.':
    - match: pcre
    - nd.discount.api.dev

  'api\d+\w\.qa\.discount\.nd\.':
    - match: pcre
    - nd.discount.api.dev

  'api\d+\w\.stg\.discount\.nd\.':
    - match: pcre
    - nd.discount.api.dev

  'api\d+\w\.discount\.nd\.':
    - match: pcre
    - nd.discount.api.dev
    - nd.discount.api.prod

## pcs admin
  'admin\.dev\.pcs\.wmp\.':
    - match: pcre
    - wmp.pcs.admin.dev

## nd wgateway api
  'api\d+\w\.dev\.wgateway\.nd\.':
    - match: pcre
    - nd.wgateway.api.dev

  'api\d+\w\.qa\.wgateway\.nd\.':
    - match: pcre
    - nd.wgateway.api.dev

  'api\d+\w\.stg\.wgateway\.nd\.':
    - match: pcre
    - nd.wgateway.api.dev

  'api\d+\w\.wgateway\.nd\.':
    - match: pcre
    - nd.wgateway.api.dev
    - nd.wgateway.api.prod

## gateway test
  'web\d+[a-z].dev\.gwprerender.nd':
    - match: pcre
    - nd.gwprerender.web.dev

  'web\d+[a-z].dev\.gwfront.nd':
    - match: pcre
    - nd.gwfront.web.dev

  'web\d+[a-z].qa\.gwprerender.nd':
    - match: pcre
    - nd.gwprerender.web.dev

  'web\d+[a-z].qa\.gwfront.nd':
    - match: pcre
    - nd.gwfront.web.dev

  'web\d+[a-z]\.gwprerender.nd':
    - match: pcre
    - nd.gwprerender.web.dev
    - nd.gwprerender.web.prod

  'web\d+[a-z]\.gwfront.nd':
    - match: pcre
    - nd.gwfront.web.dev
    - nd.gwfront.web.prod

## differencesettlementbatch
  'app\d+[a-z]\.dev.differencesettlementbatch.nd':
    - match: pcre
    - nd.payment.batch.dev

  'app\d+[a-z]\.qa.differencesettlementbatch.nd':
    - match: pcre
    - nd.payment.batch.dev

  'app\d+[a-z]\.stg.differencesettlementbatch.nd':
    - match: pcre
    - nd.payment.batch.dev

  'app\d+[a-z]\.differencesettlementbatch.nd':
    - match: pcre
    - nd.payment.batch.dev

## nd stickermatch batch
  'app\d+\w\.dev\.stickermatch\.nd\.':
    - match: pcre
    - nd.stickermatch.app.dev

  'app\d+\w\.qa\.stickermatch\.nd\.':
    - match: pcre
    - nd.stickermatch.app.dev

  'app\d+\w\.stg\.stickermatch\.nd\.':
    - match: pcre
    - nd.stickermatch.app.dev

  'app\d+\w\.stickermatch\.nd\.':
    - match: pcre
    - nd.stickermatch.app.prod

## nd cataloglisting api
  'api\d+\w\.dev\.cataloglisting\.nd\.':
    - match: pcre
    - nd.cataloglisting.api.dev

  'api\d+\w\.qa\.cataloglisting\.nd\.':
    - match: pcre
    - nd.cataloglisting.api.dev

  'api\d+\w\.stg\.cataloglisting\.nd\.':
    - match: pcre
    - nd.cataloglisting.api.dev

  'api\d+\w\.cataloglisting\.nd\.':
    - match: pcre
    - nd.cataloglisting.api.dev
    - nd.cataloglisting.api.prod

  'api\d+\w\.qualitylisting\.nd\.':
    - match: pcre
    - nd.cataloglisting.api.dev
    - nd.cataloglisting.api.prod

  'batch\d+\.cataloglisting\.nd':
    - match: pcre
    - wmp.fashion.indexer.dev
    - wmp.fashion.indexercmswsin.dev
    - nd.catalog.batch.dev 

  'batch01.qualityenv.nd':
    - match: pcre
    - wmp.fashion.indexer.dev
    - nd.catalog.batch.dev

  'batch01.testsearch.nd':
    - match: pcre
    - wmp.fashion.indexercmswsin.dev

## wmp-wmars-api
  'api\d+[a-z]\.qa\.wmars\.wmp':
    - match: pcre
    - wmp.wmars.api.dev

## wmp-autocomplete-indexe
  'batch01.esautocomplete.nd':
    - match: pcre
    - wmp.autocomplete.indexer.dev

########COUCHBASE TEST########
## nd-cbfdeal-api
  'api\d+[a-z]\.dev\.cbfdeal\.nd':
    - match: pcre
    - nd.cbfdeal.api.dev

## nd-cbdeal-api
  'api\d+[a-z]\.dev\.cbdeal\.nd':
    - match: pcre
    - nd.cbdeal.api.dev
##############################

## pcs-batch-api
  'app01a\.dev\.wpcs\.nd':
    - match: pcre
    - nd.wpcs.app.dev

  'app0[13]c\.pcs\.wmp':
    - match: pcre
    - nd.wpcs.app.dev
    - nd.wpcs.app.prod

## pcs-aid-api
  'app02a\.dev\.wpcs\.nd':
    - match: pcre
    - nd.pcs.app.dev

  'app02c\.pcs\.wmp':
    - match: pcre
    - nd.pcs.app.dev
    - nd.pcs.app.prod

## pointsaving-api
  'api\d+\w\.pointsaving\.nd\.':
    - match: pcre
    - nd.pointsaving.api.dev
    - nd.pointsaving.api.prod

## ad-clickConsumer-batch
  'consumer\d+\w\.qa\.click\.nd':
    - match: pcre
    - ad.clickConsumer.batch.dev

## ad-viewConsumer-batch
  'consumer\d+\w\.qa\.view\.nd':
    - match: pcre
    - ad.viewConsumer.batch.dev

## nd-twating-web
  'web\d+\w\.twaiting\.nd':
    - match: pcre
    - nd.twaiting.web.dev
    - nd.twaiting.web.prod

## nd-benefit-calculator
  'calculator\d+\w\.dev\.benefit\.nd':
    - match: pcre
    - nd.benefitcalculator.app.dev

  'calculator\d+\w\.qa\.benefit\.nd':
    - match: pcre
    - nd.benefitcalculator.app.dev

  'calculator\d+\w\.stg\.benefit\.nd':
    - match: pcre
    - nd.benefitcalculator.app.dev

  'calculator\d+\w\.benefit\.nd':
    - match: pcre
    - nd.benefitcalculator.app.dev
    - nd.benefitcalculator.app.prod

## nd-benefit-publisher
  'publisher\d+\w\.dev\.benefit\.nd':
    - match: pcre
    - nd.benefitpublisher.app.dev
    
  'publisher\d+\w\.qa\.benefit\.nd':
    - match: pcre
    - nd.benefitpublisher.app.dev

  'publisher\d+\w\.stg\.benefit\.nd':
    - match: pcre
    - nd.benefitpublisher.app.dev

  'publisher\d+\w\.benefit\.nd':
    - match: pcre
    - nd.benefitpublisher.app.dev
    - nd.benefitpublisher.app.prod

## wmp-wmind-batch
  'batch01.wmind.wmp':
    - match: pcre
    - wmp.wmind.batch.dev



## wmp-wmind-batch
  'batch01b.stg.crm.wmp':
    - match: pcre
    - wmp.wmind.batch.dev

## nd-wmember-batch
  'batch01a.dev.wmember.nd':
    - match: pcre
    - nd.wmember.batch.dev

