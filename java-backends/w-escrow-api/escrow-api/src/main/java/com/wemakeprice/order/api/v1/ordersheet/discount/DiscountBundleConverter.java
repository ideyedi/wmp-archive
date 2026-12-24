package com.wemakeprice.order.api.v1.ordersheet.discount;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBundle;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponShipNo;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountProduct;
import com.wemakeprice.order.adaptor.v1.ordersheet.product.ProductType;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.stream.Collectors;

public class DiscountBundleConverter {

    private DiscountBundleConverter() {
    }

    /**
     * 상품 : 최근에 담긴 상품 (장바구니/주문서 상품 목록 기준과 동일)
     * 쿠폰 : 1. 할인금액 높은, 2. 남은 유효기간 짧은, 3. 쿠폰번호 빠른 순서
     */
    public static List<DiscountBundle> from(OrderCouponBundle orderCouponBundle) {
        List<OrderCouponShipNo> orderCouponShipNos = orderCouponBundle.getOrderCouponShipNoList();
        List<DiscountBundle> discountBundles = Lists.newArrayList();

        int bundleKey = 0;
        for (OrderCouponShipNo orderCouponShipNo : orderCouponShipNos) {
            if (ObjectUtils.isEmpty(orderCouponShipNo.getOrderCouponList())) {
                continue;
            }
            OrderCoupon orderCoupon = orderCouponShipNo.getOrderCouponList().get(0);
            DiscountBundle discountBundle = DiscountBundle.builder()
                .bundleKey(bundleKey++)
                .shipPolicyNo(orderCoupon.getShipPolicyNo())
                .shipProdNo(orderCouponShipNo.getShipProdNo())
                .bundleKind(orderCoupon.getBundleKind())
                .shipSalePrice(orderCoupon.getShipSalePrice())
                .shipFee(orderCoupon.getShipFee())
                .shipType(orderCoupon.getShipType())
                .freeCondition(orderCoupon.getFreeCondition())
                .prepaymentYn(orderCoupon.getPrepaymentYn())
                .diffYn(orderCoupon.getDiffYn())
                .diffCount(orderCoupon.getDiffCount())
                .diffShipFee(orderCoupon.getDiffShipFee())
                .couponShipList(CouponDiscountConverter.fromCouponOrder(orderCoupon.getCouponShipList()))
                .build();

            if ("PRD".equals(orderCouponShipNo.getBundleKind())) {
                discountBundle.setDiscountProducts(orderCouponShipNo.getOrderCouponList().stream()
                        .map(DiscountBundleConverter::createDiscountProduct)
                        .collect(Collectors.toList())
                );
            }
            discountBundles.add(discountBundle);
        }

        for (DiscountBundle discountBundle : discountBundles) {
            for (OrderCouponShipNo orderCouponShipNo : orderCouponShipNos) {
                if ("BND".equals(orderCouponShipNo.getBundleKind()) && discountBundle.getShipPolicyNo().equals(orderCouponShipNo.getShipPolicyNo())) {
                    List<DiscountProduct> discountProducts = orderCouponShipNo.getOrderCouponList().stream()
                            .map(DiscountBundleConverter::createDiscountProduct)
                            .collect(Collectors.toList());
                        discountBundle.addDiscountProducts(discountProducts);
                }
            }
        }
        return discountBundles;
    }

    private static DiscountProduct createDiscountProduct(OrderCoupon orderCoupon) {
        return DiscountProduct.builder()
                .prodNo(orderCoupon.getProdNo())
                .prodNm(orderCoupon.getProdNm())
                .imgUrl(orderCoupon.getImgUrl())
                .salePrice(orderCoupon.getSalePrice())
                .salePriceQty(orderCoupon.getSalePriceQty())
                .productType(ProductType.valueOf(orderCoupon.getProductType().name()))
                .lcateCd(orderCoupon.getLcateCd())
                .mcateCd(orderCoupon.getMcateCd())
                .scateCd(orderCoupon.getScateCd())
                .dcateCd(orderCoupon.getDcateCd())
                .partnerId(orderCoupon.getPartnerId())
                .couponProdBasicList(CouponDiscountConverter.fromCouponOrder(orderCoupon.getCouponProdBasicList()))
                .couponProdAddList(CouponDiscountConverter.fromCouponOrder(orderCoupon.getCouponProdAddList()))
                .directProdList(DirectDiscountConverter.fromDiscountOrder(orderCoupon.getDirectProdList()))
                .discountOptList(DiscountOptConverter.fromDiscountOptOrder(orderCoupon.getCartOption()))
                .build();
    }
}
