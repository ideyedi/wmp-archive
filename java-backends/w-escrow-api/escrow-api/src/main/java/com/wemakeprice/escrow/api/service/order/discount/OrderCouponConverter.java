package com.wemakeprice.escrow.api.service.order.discount;

import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartCouponPath;
import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.escrow.common.dto.cart.CartPath;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.order.product.ProductType;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static com.wemakeprice.escrow.common.Constants.PROD_DIFF_Y;

public class OrderCouponConverter {
    private OrderCouponConverter() {
    }

    /**
     * 쿠폰팝업 Param Setting
     *
     * @param each
     * @return
     */
    public static OrderCoupon toOrderCoupon(CartCouponPath each, List<CartPath> cartPaths) {
        OrderCoupon orderCoupon = new OrderCoupon();

        orderCoupon.setProdNo(each.getProdNo());
        orderCoupon.setProductType(ProductType.from(each.getProdType()));
        orderCoupon.setProdNm(each.getProdNm());
        orderCoupon.setImgUrl(each.getImgUrl());
        orderCoupon.setSalePrice(each.getSalePrice());
        orderCoupon.setSalePriceQty(each.getSalePriceQty());
        orderCoupon.setShipPolicyNo(each.getShipPolicyNo());
        orderCoupon.setShipFee(each.getShipFee());
        orderCoupon.setShipType(each.getShipType());
        orderCoupon.setFreeCondition(each.getFreeCondition());
        orderCoupon.setBundleKind(each.getBundleKind());
        orderCoupon.setPrepaymentYn(each.getPrepaymentYn());
        orderCoupon.setDiffYn(each.getDiffYn());
        orderCoupon.setDiffCount(each.getDiffCount());
        orderCoupon.setShipSalePrice(each.getShipSalePrice());
        orderCoupon.setLcateCd(each.getLcateCd());
        orderCoupon.setMcateCd(each.getMcateCd());
        orderCoupon.setScateCd(each.getScateCd());
        orderCoupon.setDcateCd(each.getDcateCd());
        orderCoupon.setTotalAmount(each.getTotalAmount());
        orderCoupon.setCartOption(getCartOption(each, cartPaths));

        //차등수량배송비계산, shipFee:수량별 부과된 실제 배송비, diffShipFee:원배송비값
        if (PROD_DIFF_Y.equals(each.getDiffYn())) {
            orderCoupon.setDiffShipFee(each.getShipFee());
            orderCoupon.setShipFee(diffShipFee(each.getSalePriceQty(), each.getDiffCount(), each.getShipFee()));
        }
        return orderCoupon;
    }

    /**
     * 쿠폰팝업 Param Setting
     *
     * @param each
     * @return
     */
    public static OrderCoupon toOrderCoupon(Cart each) {
        OrderCoupon orderCoupon = new OrderCoupon();

        orderCoupon.setProdNo(each.getProdNo());
        orderCoupon.setProductType(ProductType.from(each.getProdType()));
        orderCoupon.setProdNm(each.getProdNm());
        orderCoupon.setImgUrl(each.getImgUrl());
        orderCoupon.setSalePrice(each.getSalePrice());
        orderCoupon.setSalePriceQty(each.getSalePriceQty());
        orderCoupon.setShipPolicyNo(each.getShipPolicyNo());
        orderCoupon.setLcateCd(each.getLcateCd());
        orderCoupon.setMcateCd(each.getMcateCd());
        orderCoupon.setScateCd(each.getScateCd());
        orderCoupon.setDcateCd(each.getDcateCd());
        orderCoupon.setCartOption(each.getCartOption());
        orderCoupon.setTotalAmount(each.getTotalAmount());

        return orderCoupon;
    }


    /**
     * 차등수량배송비 계산
     *
     * @param originQty
     * @param diffCount
     * @param shipFee
     * @return
     */
    private static long diffShipFee(long originQty, int diffCount, long shipFee) {
        long diffQuota = originQty / diffCount;
        long diffRemain = originQty % diffCount;

        if (diffRemain == 0) {
            return (shipFee * diffQuota);
        } else {
            return shipFee + (shipFee * diffQuota);
        }
    }

    private static List<CartOption> getCartOption(CartCouponPath item, List<CartPath> cartPaths) {
        if (CollectionUtils.isEmpty(cartPaths)) {
            return Collections.emptyList();
        }
        return cartPaths.stream().map(c -> CartOption.create(c.getOptNo(), c.getQty(), c.getOptPrice(), (item.getSalePrice() + c.getOptPrice()))).collect(Collectors.toList());
    }
}
