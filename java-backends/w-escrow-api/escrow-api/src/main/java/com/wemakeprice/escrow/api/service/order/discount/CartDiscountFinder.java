package com.wemakeprice.escrow.api.service.order.discount;

import com.wemakeprice.escrow.api.service.order.discount.direct.ProductDirectDiscountService;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartRequest;
import com.wemakeprice.escrow.common.dto.cart.SearchType;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import lombok.AllArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
@AllArgsConstructor
public class CartDiscountFinder {

    private CartDiscountRequestFactory cartDiscountRequestFactory;

    private ProductDirectDiscountService productDirectDiscountService;

    public List<OrderCoupon> getDirectDiscount(CartRequest cartRequest, List<Cart> cartList) {
        if (CollectionUtils.isEmpty(cartList) || cartRequest.getMid() <= 0 || cartRequest.getSearchType() != SearchType.CART) {
            return Collections.emptyList();
        }

        //즉시할인 조회용 Param Setting
        CartDiscountRequest request = cartDiscountRequestFactory.create(cartList, cartRequest.getMid(), cartRequest.getAffiliateCd());

        //즉시할인정보 조회
        productDirectDiscountService.injectCoupons(request);


        return request.getItems();
    }

}
