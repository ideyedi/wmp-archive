package com.wemakeprice.escrow.common.dto.order.coupon;

import com.google.common.base.Optional;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import lombok.Getter;

import java.text.MessageFormat;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.groupingBy;

public class OrderCouponBundle {
    @Getter
    private List<OrderCoupon> items;
    private List<OrderCouponShipNo> orderCouponShipNoList;

    private long totalDeliveryAmount;

    private List<String> shippingPolicyNos;

    private List<CouponOrderGetDto> filteredProductCoupons;
    private List<DiscountOrderGetDto> filteredDirectDiscountCoupons;

    private OrderCouponBundle(List<OrderCoupon> items, List<OrderCouponShipNo> orderCouponShipNoList) {
        this.items = items;
        this.orderCouponShipNoList = orderCouponShipNoList;
        this.totalDeliveryAmount = orderCouponShipNoList.stream().filter(OrderCouponShipNo::isShipFeeDisplayFlag).map(OrderCouponShipNo::getShipFee).reduce(0L, Long::sum);
        this.shippingPolicyNos = orderCouponShipNoList.stream().map(OrderCouponShipNo::getShipPolicyNo).collect(Collectors.toList());

        this.filteredProductCoupons = CouponDuplicateFilter.getFilteredOrderCoupons(items);
        this.filteredDirectDiscountCoupons = CouponDuplicateFilter.getFilteredDirectDiscountCoupons(items);
    }

    /**
     * 상품코드, 옵션번호로 정렬된 장바구니 리스트를
     * 배송비가 동일한 상품끼리 묶음
     * 배송비 적용대상 상품리스트 추가 (일반상품 : 상품번호, 묶음상품 : 상품번호_상품번호_....)
     */
    public static OrderCouponBundle create(List<OrderCoupon> orderCouponList) {
        //들어온 순서대로 ordering
        LinkedHashMap<String, List<OrderCoupon>> bundleCoupons = orderCouponList.stream().collect(
                groupingBy(OrderCouponBundle::toBundleKey, LinkedHashMap::new, Collectors.toList()));

        Pointer pointer = new Pointer();
        return new OrderCouponBundle(orderCouponList, bundleCoupons.values().stream()
                .map(b -> toCouponShipNo(b, pointer))
                .collect(Collectors.toList()));
    }

    public static OrderCouponBundle empty() {
        return OrderCouponBundle.create(Collections.emptyList());
    }

    public long getTotDlvAmt() {
        return totalDeliveryAmount;
    }

    public long getTotalSalePrice() {
        return orderCouponShipNoList.stream()
                .map(OrderCouponShipNo::getShipSalePrice)
                .reduce(0L, Long::sum);
    }

    public List<String> getShipNoList() {
        return shippingPolicyNos;
    }

    public List<OrderCouponShipNo> getOrderCouponShipNoList() {
        return orderCouponShipNoList;
    }

    private static OrderCouponShipNo toCouponShipNo(List<OrderCoupon> bundle, Pointer pointer) {
        int shipSalePrice = 0;
        String shipProdNo = "";
        for (OrderCoupon product : bundle) {
            shipSalePrice += product.getTotalSalePrice();
            shipProdNo += product.getProdNo() + "_";
            product.setProdSeq(pointer.getProdSeq());
        }
        OrderCoupon represent = bundle.get(0);
        OrderCouponShipNo orderCouponShipNo = new OrderCouponShipNo();
        orderCouponShipNo.setShipNoSeq(pointer.getShipNoSeq());
        orderCouponShipNo.setShipPolicyNo(represent.getShipPolicyNo());
        orderCouponShipNo.setOrderCouponList(bundle);
        orderCouponShipNo.setShipSalePrice(shipSalePrice);
        orderCouponShipNo.setShipFee(represent.getShipFee());
        orderCouponShipNo.setShipType(represent.getShipType());
        orderCouponShipNo.setFreeCondition(represent.getFreeCondition());
        orderCouponShipNo.setPrepaymentYn(represent.getPrepaymentYn());
        orderCouponShipNo.setCouponShipList(represent.getCouponShipList());
        orderCouponShipNo.setDiffYn(represent.getDiffYn());
        orderCouponShipNo.setDiffShipFee(represent.getDiffShipFee());
        orderCouponShipNo.setShipProdNo(removeProdNoLastChar(shipProdNo));
        return orderCouponShipNo;
    }

    private static String toBundleKey(OrderCoupon bundle) {
        if (Constants.SHIP_BUNDLE_KIND.equals(bundle.getBundleKind())) {
            return bundle.getShipPolicyNo();
        }
        return MessageFormat.format("{0}_{1}", bundle.getShipPolicyNo(), bundle.getProdNo());
    }

    /**
     * 배송비 대상 상품군 조합시 마지막 '_' 문자를 제거한다.
     * 일반상품군은 제거할 문자가 없음.
     *
     * @param str
     * @return
     */
    private static String removeProdNoLastChar(String str) {
        if (str.indexOf("_") > -1) {
            return str.substring(0, str.length() - 1);
        } else {
            return str;
        }
    }

    public List<CouponOrderGetDto> getFilteredProductCoupons() {
        return Optional.fromNullable(filteredProductCoupons).or(Collections.emptyList());
    }

    public List<DiscountOrderGetDto> getFilteredDirectDiscountCoupons() {
        return Optional.fromNullable(filteredDirectDiscountCoupons).or(Collections.emptyList());
    }

    public List<String> getProdNos() {
        return items.stream()
                .map(OrderCoupon::getProdNo)
                .map(String::valueOf)
                .collect(Collectors.toList());
    }

    private static class Pointer {
        private int prodSeq = 1;
        private int shipNoSeq = 1;

        public int getProdSeq() {
            return prodSeq++;
        }

        public int getShipNoSeq() {
            return shipNoSeq++;
        }
    }

    public long getCouponCount() {
        return (getFilteredProductCoupons().size() + getFilteredDirectDiscountCoupons().size());
    }

}
