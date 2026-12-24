package com.wemakeprice.escrow.api.service.order.discount.auto;

import com.wemakeprice.escrow.api.service.order.discount.OrderSheetDiscountFinder;
import com.wemakeprice.escrow.api.service.order.discount.OrderSheetDiscountRequest;
import com.wemakeprice.escrow.api.service.order.discount.OrderSheetDiscountRequestFactory;
import com.wemakeprice.escrow.api.service.order.discount.auto.apply.BySalesPrice;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBundle;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponParam;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountedBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountedProduct;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.AutoDiscountResponse;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DirectDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountProduct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AutoDiscountApplier {

    private final OrderSheetDiscountFinder orderSheetDiscountFinder;
    private final OrderSheetDiscountRequestFactory orderSheetDiscountRequestFactory;
    private final FixedPaymentCouponFinder fixedPaymentCouponFinder;

    /**
     * pc 주문서에서 자동적용 할 쿠폰 정보
     * @param orderCouponParam
     * @return
     * @throws Exception
     */
    public AutoDiscountResponse createAutoDiscountResponse(OrderCouponParam orderCouponParam) throws Exception {
        OrderSheetDiscountRequest request = orderSheetDiscountRequestFactory.create(orderCouponParam);
        OrderCouponBundle orderCouponBundle = orderSheetDiscountFinder.get(request);
        List<DiscountedProduct> autoDiscounts = new AutoDiscounter(new BySalesPrice()).maximumDiscountProducts(orderCouponBundle.getItems());

        AutoDiscountResponse autoDiscountResponse = new AutoDiscountResponse();
        autoDiscountResponse.setAutoDiscounts(autoDiscounts);
        autoDiscountResponse.setPaymentCouponMethodCd(fixedPaymentCouponFinder.findFixedPaymentMethodCd(orderCouponBundle.getItems(), orderCouponParam.getUserAgentType()));
        autoDiscountResponse.setCouponCount(orderCouponBundle.getCouponCount());
        return autoDiscountResponse;
    }

    /**
     * 상품, 배송비 할인정보에 자동 적용 설정
     * @param targetDiscountBundles
     * @param orderCouponBundle
     */
    public void applyAutoDiscountsToBundles(List<DiscountBundle> targetDiscountBundles, OrderCouponBundle orderCouponBundle) {
        AutoDiscounter autoDiscounter = new AutoDiscounter(new BySalesPrice());
        List<DiscountedProduct> discountedProducts = autoDiscounter.maximumDiscountProducts(orderCouponBundle.getItems());
        List<DiscountedBundle> discountedBundles = autoDiscounter.maximumDiscountShipping(orderCouponBundle);

        for (DiscountBundle targetDiscountBundle : targetDiscountBundles) {
            setApplyProducts(targetDiscountBundle.getDiscountProducts(), discountedProducts);
            setApplyBundles(targetDiscountBundle, discountedBundles);
        }
    }

    private void setApplyProducts(List<DiscountProduct> targetProducts, List<DiscountedProduct> discountedProducts) {
        for (DiscountedProduct autoDiscount : discountedProducts) {
            targetProducts.stream()
                    .filter(p -> p.getProdNo() == autoDiscount.getProdNo()).findFirst()
                    .ifPresent(discountProduct -> discountApply(discountProduct, autoDiscount));
        }
    }

    private void setApplyBundles(DiscountBundle targetDiscountBundle, List<DiscountedBundle> discountedBundles) {
        String shipProdNo = targetDiscountBundle.getShipProdNo();
        List<CouponDiscount> couponShipList = targetDiscountBundle.getCouponShipList();
        discountedBundles.stream()
                .filter(b -> b.getShipProdNo().equals(shipProdNo)).findFirst()
                .ifPresent(discountedBundle -> couponApply(couponShipList, discountedBundle.getShippingCouponIssueNo()));
    }

    void discountApply(DiscountProduct discountProduct, DiscountedProduct autoDiscount) {
        List<CouponDiscount> prodDiscounts = discountProduct.getCouponProdBasicList();
        List<CouponDiscount> addDiscounts = discountProduct.getCouponProdAddList();
        List<DirectDiscount> directDiscounts = discountProduct.getDirectProdList();
        if (autoDiscount.getProductCoupon() != null) {
            couponApply(prodDiscounts, autoDiscount.getProductCoupon().getIssueNo());
        }
        if (autoDiscount.getAddCoupon() != null) {
            couponApply(addDiscounts, autoDiscount.getAddCoupon().getIssueNo());
        }
        if (autoDiscount.getDirectDiscount() != null) {
            directApply(directDiscounts, autoDiscount.getDirectDiscount().getDiscountNo());
        }
    }

    private void couponApply(List<CouponDiscount> couponDiscounts, long issueNo) {
        if (ObjectUtils.isEmpty(couponDiscounts)) {
            return;
        }
        couponDiscounts.stream().filter(d -> d.getIssueNo() == issueNo).findFirst()
                .ifPresent(discount -> discount.setApply(true));
    }

    private void directApply(List<DirectDiscount> directDiscounts, int discountNo) {
        if (ObjectUtils.isEmpty(directDiscounts)) {
            return;
        }
        directDiscounts.stream().filter(d -> d.getDiscountNo() == discountNo).findFirst()
                .ifPresent(discount -> discount.setApply(true));
    }
}
