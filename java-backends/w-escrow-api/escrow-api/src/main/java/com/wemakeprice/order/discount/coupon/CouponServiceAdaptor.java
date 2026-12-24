package com.wemakeprice.order.discount.coupon;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponInfoCheckForOrderGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountInfoCheckForOrderGetDto;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscountCart;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.order.coupon.OrderDiscountType;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.escrow.support.coupon.RemoteCoupon;
import com.wemakeprice.escrow.support.coupon.RemoteCouponRequest;
import com.wemakeprice.escrow.support.coupon.RemoteCouponUse;
import com.wemakeprice.escrow.support.discount.RemoteDiscount;
import com.wemakeprice.escrow.support.dto.PurchaseResponse;
import com.wemakeprice.escrow.support.vertical.benefit.VBenefitAdaptor;
import com.wemakeprice.green.web.client.header.WmpAppName;
import com.wemakeprice.order.coupon.CanBeACoupon;
import com.wemakeprice.order.create.PurchaseStep;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class CouponServiceAdaptor {

    private final CouponAdaptor couponAdaptor;
    private final VBenefitAdaptor vBenefitAdaptor;

    public CouponInfoCheckForOrderGetDto getCoupon(Integer couponNo, Long issueNo) {
        List<RemoteCoupon> remoteCoupons = couponAdaptor.getCoupons(Lists.newArrayList(RemoteCouponRequest.of(couponNo, issueNo)));
        if (CollectionUtils.isEmpty(remoteCoupons)) {
            return null;
        }
        return CouponDtoConverter.toCouponInfoCheckForOrderGetDto(remoteCoupons.get(0));
    }

    public List<Coupon> getCoupons(PaymentOrder paymentOrder) {
        List<CanBeACoupon> request = Lists.newArrayList(paymentOrder.getOrderDiscount());
        request.add(paymentOrder.getOrderDiscountCart());

        List<RemoteCouponRequest> couponRequests = request.stream()
            .filter(Objects::nonNull)
            .filter(CanBeACoupon::isCoupon)
            .map(c -> RemoteCouponRequest.of(c.getCouponNo(), c.getIssueNo()))
            .collect(Collectors.toList());

        List<RemoteCoupon> remoteCoupons = couponAdaptor.getCoupons(couponRequests);
        return remoteCoupons.stream().map(Coupon::create).collect(Collectors.toList());
    }

    public void use(OrderRequest request) {
        PaymentOrder paymentOrder = request.getPaymentOrder();
        List<RemoteCouponUse> remoteCouponUseList = extractTargetCouponUse(paymentOrder);
        if (CollectionUtils.isEmpty(remoteCouponUseList)) {
            return;
        }

        if (request.isWStyleApp()) {
            vBenefitAdaptor.use(paymentOrder.getPurchase().getMid(), remoteCouponUseList);
        } else {
            couponAdaptor.use(paymentOrder.getPurchase().getMid(), remoteCouponUseList);
        }
        request.addStep(PurchaseStep.Step.COUPON);
    }

    private List<RemoteCouponUse> extractTargetCouponUse(PaymentOrder paymentOrder) {
        List<OrderDiscount> orderDiscountList = paymentOrder.getOrderDiscount();
        List<RemoteCouponUse> remoteCouponUseList = Optional.ofNullable(orderDiscountList)
                .map(discounts -> discounts.stream()
                        .filter(d -> d.getOrderDiscountType().isCoupon())
                        .map(discountCoupon ->
                            new RemoteCouponUse(discountCoupon.getCouponNo(),
                                    discountCoupon.getDiscountPrice(), discountCoupon.getIssueNo())
                        )
                        .collect(Collectors.toList())
                ).orElse(new ArrayList<>());

        OrderDiscountCart orderDiscountCart = paymentOrder.getOrderDiscountCart();
        if (orderDiscountCart != null && OrderDiscountType.CART_COUPON.getCode().equals(orderDiscountCart.getDiscountKind())) {
            remoteCouponUseList.add(new RemoteCouponUse(orderDiscountCart.getCouponNo(),
                    orderDiscountCart.getDiscountPrice(), orderDiscountCart.getIssueNo()));
        }
        return remoteCouponUseList;
    }

    /**
     * 주문생성 오류시 사용처리된 쿠폰에 대해서 미사용처리를 합니다.
     */
    public void cancel(OrderRequest orderRequest) {
        if (orderRequest.isProcessed(PurchaseStep.Step.COUPON)) {
            cancel(orderRequest.getPaymentOrder());
        }
    }

    void cancel(PaymentOrder paymentOrder) {
        //사용처리된 쿠폰을 미사용상태로 변경합니다.(상품쿠폰 처리)
        List<RemoteCouponUse> remoteCouponUseList = extractTargetCouponUse(paymentOrder);
        if (CollectionUtils.isEmpty(remoteCouponUseList)) {
            return;
        }
        couponAdaptor.cancel(paymentOrder.getPurchase().getMid(), remoteCouponUseList);
    }

    public String validateUserBuyDate(long mid, int nonPurchasePeriod) {
        PurchaseResponse response = couponAdaptor.validateUserBuyDate(mid, nonPurchasePeriod);
        return response.getReturnCode();
    }

    public DiscountInfoCheckForOrderGetDto getDiscount(long discountNo) {
        RemoteDiscount discount = couponAdaptor.getDiscount(discountNo);
        return DiscountDtoConverter.toDiscountInfoCheckForOrderGetDto(discount);
    }
}
