package com.wemakeprice.escrow.api.service.order.discount;

import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.partner.PartnerService;
import com.wemakeprice.escrow.api.util.AppPlatformUtils;
import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderByProdSetDto;
import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderSetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponDiscountCheck;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponDiscountCheckParam;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.partner.AffiliateChannelInfo;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.model.YesNoType;
import com.wemakeprice.escrow.order.coupon.OrderDiscountType;
import com.wemakeprice.escrow.support.coupon.RemoteBenefitProd;
import com.wemakeprice.escrow.support.coupon.RemoteBenefitRequest;
import com.wemakeprice.escrow.support.coupon.RemoteBenefitValidRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;


@Component
@RequiredArgsConstructor
public class BenefitRequestFactory {

    private final PartnerService partnerService;

    public RemoteBenefitRequest create(OrderSheetDiscountRequest request) {
        RemoteBenefitRequest remoteBenefitRequest = new RemoteBenefitRequest();
        remoteBenefitRequest.setMid(request.getOrderCouponParam().getMid());
        remoteBenefitRequest.setAgentType(request.getOrderCouponParam().getUserAgentType());
        remoteBenefitRequest.setChannelId(request.getOrderCouponParam().getAffiliateCd());
        remoteBenefitRequest.setBenefitForOrderByProdSetDtoList(request.getItems().stream().map(BenefitRequestFactory::create).collect(Collectors.toList()));
        remoteBenefitRequest.setAppName(AppPlatformUtils.getAppPlatform().getAppName());
        return remoteBenefitRequest;
    }

    public static RemoteBenefitProd create(OrderCoupon item) {
        RemoteBenefitProd benefitProd = new RemoteBenefitProd();
        benefitProd.setProdNo(item.getProdNo());
        benefitProd.setLcate(item.getLcateCd());
        benefitProd.setMcate(item.getMcateCd());
        benefitProd.setScate(item.getScateCd());
        benefitProd.setDcate(item.getDcateCd());
        return benefitProd;
    }

    public RemoteBenefitRequest create(BenefitForOrderSetDto benefitDto) {
        RemoteBenefitRequest remoteBenefitRequest = new RemoteBenefitRequest();
        remoteBenefitRequest.setMid(benefitDto.getMid());
        remoteBenefitRequest.setAgentType(benefitDto.getAgentType());
        remoteBenefitRequest.setChannelId(benefitDto.getChannelId());
        remoteBenefitRequest.setBenefitForOrderByProdSetDtoList(benefitDto.getBenefitForOrderByProdSetDtoList().stream()
            .map(BenefitRequestFactory::create)
            .collect(Collectors.toList()));
        remoteBenefitRequest.setAppName(AppPlatformUtils.getAppPlatform().getAppName());

        return remoteBenefitRequest;
    }

    public static RemoteBenefitProd create(BenefitForOrderByProdSetDto prod) {
        RemoteBenefitProd benefitProd = new RemoteBenefitProd();
        benefitProd.setProdNo(prod.getProdNo());
        benefitProd.setLcate(prod.getLcate());
        benefitProd.setMcate(prod.getMcate());
        benefitProd.setScate(prod.getScate());
        benefitProd.setDcate(prod.getDcate());
        return benefitProd;
    }

    public RemoteBenefitValidRequest createValidRequest(OrderRequest request, OrderDiscountType discountType) {
        List<RemoteBenefitRequest> benefitRequests = getDiscounts(request, discountType).stream()
            .map(c -> getBenefitRequest(c, request))
            .collect(Collectors.toList());

        return create(request.getPaymentOrder(), benefitRequests);
    }

    public RemoteBenefitValidRequest create(PaymentOrder paymentOrder, List<RemoteBenefitRequest> remoteBenefitRequest) {
        RemoteBenefitValidRequest benefitValidRequest = new RemoteBenefitValidRequest();
        benefitValidRequest.setMid(paymentOrder.getUser().getMid());
        benefitValidRequest.setChannelId(paymentOrder.getAffiliateCd());
        benefitValidRequest.setAgentType(paymentOrder.getUserAgentType());
        benefitValidRequest.setValidDtYn("Y");

        if (!ObjectUtils.isEmpty(paymentOrder.getAffiliateChannelInfo()) && !StringUtils.isEmpty(paymentOrder.getAffiliateChannelInfo().getDirectVisitCouponYn())) {
            benefitValidRequest.setDirectVisitCouponYn(paymentOrder.getAffiliateChannelInfo().getDirectVisitCouponYn());
        }
        benefitValidRequest.setBenefitForOrderSetDtoList(remoteBenefitRequest);
        benefitValidRequest.setAppName(AppPlatformUtils.getAppPlatform().getAppName());
        return benefitValidRequest;
    }

    public RemoteBenefitValidRequest createValidRequest(OrderCouponDiscountCheckParam orderCouponDiscountCheckParam, OrderDiscountType discountType) {

        RemoteBenefitValidRequest benefitValidRequest = new RemoteBenefitValidRequest();
        benefitValidRequest.setMid(orderCouponDiscountCheckParam.getMid());
        benefitValidRequest.setChannelId(orderCouponDiscountCheckParam.getAffiliateCd());

        // 쿠폰인 경우에만 userAgentType 세팅.
        if (discountType.isCoupon()) {
            benefitValidRequest.setAgentType(orderCouponDiscountCheckParam.getUserAgentType());
        }
        benefitValidRequest.setValidDtYn(YesNoType.NO.stringValue());

        /* 제휴채널 정보 셋팅 */
        AffiliateChannelInfo affiliateChannelInfo = partnerService.getAffiliateChannelInfo(orderCouponDiscountCheckParam.getAffiliateCd());
        if (!ObjectUtils.isEmpty(affiliateChannelInfo) && !StringUtils.isEmpty(affiliateChannelInfo.getDirectVisitCouponYn())) {
            benefitValidRequest.setDirectVisitCouponYn(affiliateChannelInfo.getDirectVisitCouponYn());
        }

        List<RemoteBenefitRequest> benefitRequests = new ArrayList<>();
        List<OrderCouponDiscountCheck> orderCouponDiscountChecks = getOrderCouponDiscountCheck(orderCouponDiscountCheckParam, discountType);
        for (OrderCouponDiscountCheck orderDiscountCheck : orderCouponDiscountChecks) {

            List<RemoteBenefitProd> benefitProds = orderDiscountCheck.getProdNoList().stream()
                .map(prodNo -> RemoteBenefitProd.create(prodNo
                    , orderDiscountCheck.getLcateCd()
                    , orderDiscountCheck.getMcateCd()
                    , orderDiscountCheck.getScateCd()
                    , orderDiscountCheck.getDcateCd()
                ))
                .collect(Collectors.toList());

            RemoteBenefitRequest benefitRequest = RemoteBenefitRequest.create(
                orderDiscountCheck.getIssueNo()
                , orderDiscountCheck.getCouponNo()
                , orderDiscountCheck.getDiscountNo()
                , benefitProds
            );

            benefitRequests.add(benefitRequest);
        }
        benefitValidRequest.setBenefitForOrderSetDtoList(benefitRequests);
        benefitValidRequest.setAppName(AppPlatformUtils.getAppPlatform().getAppName());

        return benefitValidRequest;
    }

    private List<OrderCouponDiscountCheck> getOrderCouponDiscountCheck(OrderCouponDiscountCheckParam orderCouponDiscountCheckParam, OrderDiscountType discountType) {

        List<OrderCouponDiscountCheck> orderCouponDiscountChecks;
        switch (discountType) {
            case PROD_COUPON:
                orderCouponDiscountChecks = orderCouponDiscountCheckParam.getProdCouponCheck();
                break;

            case SHIP_COUPON:
                orderCouponDiscountChecks = orderCouponDiscountCheckParam.getShipCouponCheck();
                break;

            case AFFI_DISCOUNT:
                orderCouponDiscountChecks = orderCouponDiscountCheckParam.getDiscountCheck();
                break;

            case CART_COUPON:
                orderCouponDiscountChecks = orderCouponDiscountCheckParam.getCartCouponCheck();
                break;

            case CARD_DISCOUNT:
                orderCouponDiscountChecks = orderCouponDiscountCheckParam.getCardDiscountCheck();
                break;

            default:
                throw new IllegalArgumentException();
        }

        return orderCouponDiscountChecks;
    }

    private RemoteBenefitRequest getBenefitRequest(OrderDiscount discount, OrderRequest orderRequest) {
        List<RemoteBenefitProd> remoteBenefitProds = discount.getTargetProductNos().stream()
            .map(prodNo -> {
                Prod p = orderRequest.getProduct(prodNo);
                return RemoteBenefitProd.create(p.getBasic().getProdNo(), p.getBasic().getLcateCd(), p.getBasic().getMcateCd(), p.getBasic().getScateCd(), p.getBasic().getDcateCd());
        }).collect(Collectors.toList());

        return RemoteBenefitRequest.create(discount.getIssueNo(), discount.getCouponNo(), discount.getDiscountNo(), remoteBenefitProds);
    }

    private List<OrderDiscount> getDiscounts(OrderRequest request, OrderDiscountType discountType) {

        switch (discountType) {
            case PROD_COUPON:
                return request.getProductCoupons();

            case SHIP_COUPON:
                return request.getShipCoupons();

            case PROD_DISCOUNT:
                return request.getDiscountCoupons();

            default:
                return Collections.emptyList();
        }
    }
}
