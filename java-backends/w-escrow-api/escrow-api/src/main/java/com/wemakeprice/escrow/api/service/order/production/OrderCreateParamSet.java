package com.wemakeprice.escrow.api.service.order.production;

import com.google.common.annotations.VisibleForTesting;
import com.wemakeprice.escrow.api.service.cart.PrdService;
import com.wemakeprice.escrow.api.service.cart.PrdServiceHelper.DBType;
import com.wemakeprice.escrow.api.service.cashReceipt.CashReceiptService;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.order.OrderItem;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscountCart;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.order.production.OrderTicket;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentStatus;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.OptionProd;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Ticket;
import com.wemakeprice.escrow.common.dto.stock.StockBuy;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.model.TicketLinkType;
import com.wemakeprice.escrow.common.model.TicketValidPeriodType;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.crypto.CryptoService;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import com.wemakeprice.order.create.validator.cashReceipt.CashReceiptType;
import com.wemakeprice.order.discount.coupon.Coupon;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderCreateParamSet {

    private final CryptoService cryptoService;
    private final PrdService prdService;
    private final CashReceiptService cashReceiptService;

    /**
     * 주문생성 대상 상품/옵션에 대하여 상품API를 조회한다.
     */
    public List<Prod> getProdApi(PaymentOrder paymentOrder, long mid) {
        List<OptionProd> optionProds = this.createProdOptionParam(paymentOrder.getBundleList());
        return prdService.optionSelectV2(optionProds, DBType.MASTER, mid);
    }

    /**
     * 결제상세정보(Payment) Param Setting
     * 현금영수증 정보 초기화(결제수단이 카드,간편결제,휴대폰일경우)
     * 현금영수증 발급요청이 휴대폰일경우 휴대폰번호 암호화
     */
    public void setPayment(Payment paymentParam, long paymentNo, long paymentPrice, long dbMid) {
        paymentParam.setPaymentNo(paymentNo);
        paymentParam.setRegDt(DateTimeUtils.getToday());
        paymentParam.setChgDt(DateTimeUtils.getToday());
        paymentParam.setRequestDt(DateTimeUtils.getToday());
        paymentParam.setPaymentStatus(PaymentStatus.F1);
        paymentParam.setAmount(paymentPrice);
        paymentParam.setRegId(String.valueOf(dbMid));
        paymentParam.setChgId(String.valueOf(dbMid));
    }

    public void setCashReceipt(Payment payment, PaymentOrder paymentOrder) {
        if (cashReceiptService.isSkipCashReceiptByBundles(paymentOrder.getBundleList())) {
            payment.setCashReceiptNo("");
            payment.setCashReceiptType("");
            payment.setCashReceiptUsage("NO");
        }
        /** 현금영수증 정보 불필요한 결제수단은 현금영수증 객체 초기화 간편결제는 원더페이가 아닐 경우에만 초기화한다 **/
        if (cashReceiptService.isSkipCashReceiptByPaymentMethod(payment)) {
            payment.setCashReceiptNo("");
            payment.setCashReceiptType("");
            payment.setCashReceiptUsage("");
        }
        /** 현금영수증 발생요청시 휴대폰일경우 해당번호 암호화 **/
        if (CashReceiptType.M.name().equals(payment.getCashReceiptType())) {
            payment.setCashReceiptNo(cryptoService.encryptMobile(payment.getCashReceiptNo()));
        }
    }

    /**
     * 구매정보(Purchase) Param Setting
     */
    public Purchase setPurchase(OrderRequest request) {
        PaymentOrder paymentOrder = request.getPaymentOrder();
        User user = request.getUser();

        Purchase purchase = paymentOrder.getPurchase();
        purchase.setPaymentNo(paymentOrder.getPaymentSeed().getPaymentNo());
        purchase.setCartPathNo(paymentOrder.getCartPathSeed().getCartPathNo());
        purchase.setOrderDt(request.getWasOrderDt());
        purchase.setTotPaymentPrice(purchase.getPgPaymentPrice() + purchase.getPointPaymentPrice());
        // 주문자성명 암호화
        purchase.setBuyerNm(cryptoService.encryptName(user.getUserName()));
        // 보내는사람성명 암호화
        purchase.setSenderNm(cryptoService.encryptName(purchase.getSenderNm()));
        // 주문자연락처 암호화
        // 주문자연락처번호가 없으면 받는자 연락처 번호로 대체함.
        if (StringUtils.isBlank(user.getMobile().replace("-", ""))) {
            purchase.setBuyerPhone(cryptoService.encryptMobile(request.getShippingAddress().getPhone()));
        } else {
            purchase.setBuyerPhone(cryptoService.encryptMobile(user.getMobile().replace("-", "")));
        }
        purchase.setPlatform(paymentOrder.getUserAgentType());
        purchase.setOsType(paymentOrder.getUserDeviceOsType());
        purchase.setAffiliateCd(paymentOrder.getAffiliateCd());
        purchase.setAffiliateExtraNo(paymentOrder.getAffiliateExtraNo());
        purchase.setMid(user.getMid());
        purchase.setRegDt(DateTimeUtils.getToday());
        purchase.setChgDt(DateTimeUtils.getToday());

        // 사용자분류값이 존재할경우 설정처리
        if (user.getUserClassify() != null) {
            purchase.setUserClassify(user.getUserClassify());
        }

        // 주문유형설정(Default Normal)
        purchase.setOrderType(OrderLogicUtil.getOrderType(paymentOrder.getPurchaseMart()));

        // AppNm 저장(WMP:위메프앱)
        purchase.setAppNm(request.getAppNm());

        purchase.setKeyword(getKeyword(paymentOrder));
        return purchase;
    }

    /**
     * 할인정보(Order_discount) Param Setting
     * order_discount 객체 생성 후 리턴
     */
    public OrderDiscount createOrderDiscount(Long purchaseNo, long mid, String discountKind, int discountNo, String discountType, long discountPrice
            , int couponNo, int discountRate, long issueNo) {
        OrderDiscount orderDiscount = new OrderDiscount();
        orderDiscount.setPurchaseNo(purchaseNo);
        orderDiscount.setMid(mid);
        orderDiscount.setDiscountKind(discountKind);
        orderDiscount.setDiscountNo(discountNo);
        orderDiscount.setDiscountType(discountType);
        orderDiscount.setDiscountPrice(discountPrice);
        orderDiscount.setCouponNo(couponNo);
        orderDiscount.setIssueNo(issueNo);
        orderDiscount.setDiscountRate(discountRate);
        orderDiscount.setRegDt(DateTimeUtils.getToday());
        return orderDiscount;
    }

    /**
     * 할인정보(Order_discount) Param Setting
     */
    public void setOrderDiscount(OrderDiscount orderDiscount, Coupon coupon, String provider) {
        setOrderDiscount(orderDiscount, coupon.getDiscountRate(), coupon.getDiscountMax(), coupon.getPurchaseMin()
            , coupon.getWmpChargeRate(), coupon.getSellerChargeRate(), coupon.getCardChargeRate(), coupon.getApplyTypeCode()
            , coupon.getIsSupportWmp().getCode(), provider, coupon.getIsSupportWmpExcept().getCode());
    }

    public void setOrderDiscount(OrderDiscount orderDiscount, int discountRate, int discountMax, int purchaseMin, int wmpChargeRate, int sellerChargeRate
            , int cardChargeRate, String applyType, String isSupportWmp, String provider, String isSupportWmpExcept) {
        orderDiscount.setDiscountRate(discountRate);
        orderDiscount.setDiscountMax(discountMax);
        orderDiscount.setPurchaseMin(purchaseMin);
        orderDiscount.setWmpChargeRate(wmpChargeRate);
        orderDiscount.setSellerChargeRate(sellerChargeRate);
        orderDiscount.setCardChargeRate(cardChargeRate);
        orderDiscount.setApplyType(applyType);
        orderDiscount.setIsSupportWmp(EscrowStringUtils.NVL(isSupportWmp, "N"));
        orderDiscount.setIsSupportWmpExcept(EscrowStringUtils.NVL(isSupportWmpExcept, "N"));

        // Validation 에서 사용
        orderDiscount.setProvider(provider);
    }

    /**
     * 장바구니할인(Order_discount_cart) Param Setting
     */
    public OrderDiscountCart createOrderDiscountCart(long orderDiscountNo, long purchaseNo, String prodNo, String discountRate, long discountPrice) {
        OrderDiscountCart orderDiscountCart = new OrderDiscountCart();
        orderDiscountCart.setOrderDiscountNo(orderDiscountNo);
        orderDiscountCart.setPurchaseNo(purchaseNo);
        orderDiscountCart.setProdNo(prodNo);
        orderDiscountCart.setDiscountRate(discountRate);
        orderDiscountCart.setDiscountPrice(discountPrice);
        orderDiscountCart.setRegDt(DateTimeUtils.getToday());
        return orderDiscountCart;
    }

    /**
     * stock_buy 관련 ParamSetting
     */
    public StockBuy createStockBuy(long stockSellNo, int buyQty, String buyStatus, String remainChgYn, String regDt, String chgDt) {
        StockBuy stockBuy = new StockBuy();
        stockBuy.setStockSellNo(stockSellNo);
        stockBuy.setBuyQty(buyQty);
        stockBuy.setBuyStatus(buyStatus);
        stockBuy.setRemainChgYn(remainChgYn);
        stockBuy.setRegDt(regDt);
        stockBuy.setChgDt(chgDt);
        return stockBuy;
    }

    /**
     * order_prod 관련 ParamSetting
     */
    public void setOrderProd(OrderProd orderProd, Prod resultProd, Basic basic, long bundleNo, long purchaseNo, UserAgentType userAgentType, UserDeviceOsType userDeviceOsType
            , Long affiliateCd, String affiliateExtraNo, String cultureCostYn) {
        orderProd.setProdNm(resultProd.getBasic().getProdNm());
        orderProd.setTradeType(basic.getTransType());
        orderProd.setTaxYn(resultProd.getSale().getTaxYn());
        orderProd.setPartnerId(basic.getPartnerId());
        orderProd.setSellerProdCd(EscrowStringUtils.NVL(resultProd.getEtc().getSellerProdCd()));
        orderProd.setMdEmpNo(resultProd.getEtc().getMdEmpNo());
        orderProd.setBundleNo(bundleNo);
        orderProd.setPurchaseNo(purchaseNo);
        orderProd.setLcateCd(basic.getLcateCd());
        orderProd.setMcateCd(basic.getMcateCd());
        orderProd.setScateCd(basic.getScateCd());
        orderProd.setDcateCd(basic.getDcateCd());
        orderProd.setPlatform(userAgentType);
        orderProd.setOsType(userDeviceOsType);
        orderProd.setPurchaseMinCount(resultProd.getSale().getPurchaseMinCount());
        orderProd.setOriginPrice(resultProd.getSale().getOriginPrice());    // 상품 정상가격
        orderProd.setAffiliateCd(affiliateCd);
        orderProd.setAffiliateExtraNo(affiliateExtraNo);
        orderProd.setOptSelUseYn(resultProd.getOption().getSel().getOptUseYn());
        orderProd.setOptTxtUseYn(resultProd.getOption().getTxt().getOptUseYn());
        orderProd.setIsbn13(this.getOrderProdIsbn13(cultureCostYn, resultProd)); /* 문화비소득공제 ISBN코드 정보 추가 */
        orderProd.setEpYn(resultProd.getEtc().getEpYn());   //가격비교 등록여부 (Y:등록, N:미등록)
        orderProd.setEpDiscountSupportYn(resultProd.getEtc().getEpDiscountSupportYn()); //위메프 할인 지원 여부(Y:지원, N:지원안함)
        orderProd.setMallType(basic.getMallType()); // 판매유형
        orderProd.setProdType(basic.getProdType()); // 상품유형
    }

    /**
     * order_opt 관련 ParamSetting
     */
    public void setOrderOpt(OrderOpt orderOpt, Prod resultProd, OrderProd orderProd) {
        orderOpt.setOrderNo(orderProd.getOrderNo());
        orderOpt.setTopt1Title(EscrowStringUtils.NVL(resultProd.getOption().getTxt().getOptTitle1()));
        orderOpt.setTopt2Title(EscrowStringUtils.NVL(resultProd.getOption().getTxt().getOptTitle2()));
        orderOpt.setSelectedOption(resultProd.getOption().getSel());
    }

    /**
     * order_ticket 관련 ParamSetting
     */
    public OrderTicket createOrderTicket(long purchaseNo, long bundleNo, OrderOpt orderOpt, OrderProd orderProd, Ticket ticket, String orderDt) {
        OrderTicket orderTicket = new OrderTicket();
        orderTicket.setPurchaseNo(purchaseNo);
        orderTicket.setBundleNo(bundleNo);
        orderTicket.setOrderNo(orderOpt.getOrderNo());
        orderTicket.setOrderOptNo(orderOpt.getOrderOptNo());
        orderTicket.setSellerOptCd(orderOpt.getSellerOptCd());
        orderTicket.setIssueChannel(orderProd.getIssueChannel());
        orderTicket.setProdType(orderProd.getProdType());
        orderTicket.setLinkType(ticket.getLinkType());
        orderTicket.setRegId(Constants.REG_ID_MYPAGE);

        if (TicketLinkType.INTERNAL.name().equals(ticket.getLinkType()) || TicketLinkType.PARTNER.name().equals(ticket.getLinkType())) {
            switch (TicketValidPeriodType.from(ticket.getValidPeriod())) {
                case PERIOD:
                    orderTicket.setTicketValidStartDt(ticket.getValidStartDt() + " 00:00:00");
                    orderTicket.setTicketValidEndDt(ticket.getValidEndDt() + " 23:59:59");
                    break;

                case DATE:
                    // 유효기간이 구매일 당일인 경우 0, 다음날까지인 경우 1
                    String validStartDt = DateTimeUtils.parseDate(DateTimeUtils.parseDate(orderDt, DateTimeUtils.LONG_DATE_TIME), DateTimeUtils.SHORT_DATE);
                    String validEndDt = DateTimeUtils.parseDate(DateTimeUtils.addDays(DateTimeUtils.getCurrentDate(), ticket.getValidDay()), DateTimeUtils.SHORT_DATE);
                    orderTicket.setTicketValidStartDt(validStartDt + " 00:00:00");
                    orderTicket.setTicketValidEndDt(validEndDt + " 23:59:59");
                    break;

                default: break;
            }
        }
        return orderTicket;
    }

    /**
     * order_item관련 ParamSetting
     */
    public OrderItem createOrderItem(long orderNo, long orderOptNo, String itemNo, long optNo, long prodNo, int itemCount, long salePrice) {
        OrderItem orderItem = new OrderItem();
        orderItem.setOrderNo(orderNo);
        orderItem.setOrderOptNo(orderOptNo);
        orderItem.setItemNo(itemNo);
        orderItem.setOptNo(optNo);
        orderItem.setProdNo(prodNo);
        orderItem.setItemCount(itemCount);
        orderItem.setSalePrice(salePrice);
        orderItem.setRegDt(DateTimeUtils.getToday());
        return orderItem;
    }

    /**
     * fdeal-api) 상품 조회를 위한 requestParam 생성
     */
    public List<OptionProd> createProdOptionParam(List<Bundle> bundleList) {
        return bundleList
                .stream()
                .flatMap(o -> o.getOrderProdList().stream())
                .map(p -> {
                    OptionProd optionProd = new OptionProd();
                    optionProd.setProdNo(p.getProdNo());
                    optionProd.setOptNoList(p.getOrderOpt().stream()
                        .map(OrderOpt::getOptNo)
                        .collect(Collectors.toList()));
                    optionProd.setBranchId(p.getBranchId());
                    return optionProd;
                })
            .collect(Collectors.toList());
    }

    /**
     * 문화비소득공제 ISBN코드 설정
     */
    @VisibleForTesting
    String getOrderProdIsbn13(String cultureCostYn, Prod prod) {
        /* 문화비소득공제 ISBN코드 정보 추가 */
        if ("Y".equals(cultureCostYn) && prod.getAddition().isIsbn()) {
            if (prod.getAddition().isIsbn13Code()) {
                return prod.getAddition().getIsbn13();
            } else if (prod.getAddition().isIsbn10Code()) {
                return prod.getAddition().getIsbn10();
            }
        }
        return null;
    }

    @VisibleForTesting
    String getKeyword(PaymentOrder paymentOrder) {

        if (paymentOrder.getAffiliateCd() == null || paymentOrder.getAffiliateCd() <= 0) {
            return null;
        }

        if (StringUtils.isNotBlank(paymentOrder.getUtmTerm())) {
            try {
                log.info("[utmTerm] getKeyword > utmTerm[{}], affiliateCd[{}]", paymentOrder.getUtmTerm(), paymentOrder.getAffiliateCd());
                if (paymentOrder.getUtmTerm().length() > 25) { // 한/영 포함 25자릿수 제한
                    log.warn("[utmTerm] length over > [{}]", paymentOrder.getUtmTerm());
                    return paymentOrder.getUtmTerm().substring(0, 25);
                }
                return paymentOrder.getUtmTerm();

            } catch (IllegalArgumentException e) {
                log.warn("[utmTerm] getKeyword error > utmTerm[{}], affiliateCd[{}], Exception[{}]", paymentOrder.getUtmTerm(), paymentOrder.getAffiliateCd(), e.getMessage());
                return null;
            }
        }
        return null;
    }
}
