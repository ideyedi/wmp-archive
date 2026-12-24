package com.wemakeprice.escrow.api.service.order.production.request;

import com.wemakeprice.escrow.api.service.order.production.OrderCreateParamSet;
import com.wemakeprice.escrow.api.service.order.production.OrderMembershipLogic;
import com.wemakeprice.escrow.api.service.order.production.OrderUserLogic;
import com.wemakeprice.escrow.api.service.partner.PartnerService;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.support.wmember.dto.Membership;
import com.wemakeprice.order.discount.coupon.Coupon;
import com.wemakeprice.order.discount.coupon.CouponServiceAdaptor;
import com.wemakeprice.order.product.PurchaseProdTypeCreator;
import java.util.List;
import java.util.function.LongFunction;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class OrderRequestAggregator {

    private final OrderCreateParamSet orderCreateParamSet;
    private final OrderUserLogic orderUserLogic;
    private final OrderMembershipLogic orderMembershipLogic;
    private final PartnerService partnerService;
    private final CouponServiceAdaptor couponServiceAdaptor;
    private final PurchaseProdTypeCreator purchaseProdTypeCreator;

    public OrderRequest createForValidation(long mid, PaymentOrder paymentOrder) throws Exception {
        return create(mid, paymentOrder, orderMembershipLogic::createDefaultMembership);
    }

    public OrderRequest createForOrder(long mid, PaymentOrder paymentOrder) throws Exception {
        return create(mid, paymentOrder, orderMembershipLogic::findMembershipForOrder);
    }

    private OrderRequest create(long mid, PaymentOrder paymentOrder, LongFunction<Membership> expression) throws Exception {
        /* 유저 정보 처리 */
        User user = orderUserLogic.userProcess(paymentOrder.getJoinNonuserParam(), mid);
        paymentOrder.setUser(user);

        /* 유저 Membership(회원 등급) 조회 */
        Membership membership = expression.apply(mid);

        /* 제휴채널 정보 셋팅 */
        paymentOrder.setAffiliateChannelInfo(partnerService.getAffiliateChannelInfo(paymentOrder.getAffiliateCd()));

        // cartPathSeed 셋팅 - 주문완료 후 장바구니 삭제시, cache Key 생성을 위한 Data
        paymentOrder.getCartPathSeed().setMid(mid);
        paymentOrder.getCartPathSeed().setSessionId(paymentOrder.getCartHeader().getSessionId());

        List<Prod> products = orderCreateParamSet.getProdApi(paymentOrder, mid);

        List<Coupon> coupons = couponServiceAdaptor.getCoupons(paymentOrder);

        PurchaseProdType purchaseProdType = purchaseProdTypeCreator.create(products);
        return OrderRequest.create(paymentOrder, products, purchaseProdType, coupons, membership);
    }


}
