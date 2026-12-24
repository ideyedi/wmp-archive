package com.wemakeprice.escrow.api.service.order.discount;

import com.wemakeprice.escrow.api.mapper.order.CartPathSelectMapper;
import com.wemakeprice.escrow.common.dto.cart.CartCouponPath;
import com.wemakeprice.escrow.common.dto.cart.CartPath;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponParam;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.util.CollectionUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderSheetDiscountRequestFactory {

    private final CartPathSelectMapper cartPathSelectMapper;
    private final OrderCouponPaymentPolicyService orderCouponPaymentPolicyService;


    public OrderSheetDiscountRequest create(OrderCouponParam orderCouponParam) {

        //주문서 쿠폰대상상품정보 조회
        List<CartCouponPath> cartCouponPathList = cartPathSelectMapper.selectCartCouponList(orderCouponParam.getCartPathNo(), orderCouponParam.getMid());

        // 쿠폰대상상품정보 데이터 존재하지 않을경우,
        if (CollectionUtils.isEmpty(cartCouponPathList)) {
            return OrderSheetDiscountRequest.empty(orderCouponParam);
        }

        //우선순위 결제수단 조회
        Map<Long, List<CartPath>> cartPathMap = getCartPathMap(orderCouponParam.getCartPathNo());
        OrderCouponPaymentPolicy orderCouponPaymentPolicy = orderCouponPaymentPolicyService.get(orderCouponParam, cartCouponPathList);
        List<OrderCoupon> items = cartCouponPathList.stream()
            .map(item -> OrderCouponConverter.toOrderCoupon(item, cartPathMap.get(item.getProdNo())))
            .collect(Collectors.toList());   //쿠폰적용 대상상품 저장

        return OrderSheetDiscountRequest.create(orderCouponParam, items, orderCouponPaymentPolicy);
    }

    private Map<Long, List<CartPath>> getCartPathMap(long cartPathNo) {
        List<CartPath> cartPaths = cartPathSelectMapper.selectCartPath(cartPathNo);
        if (CollectionUtils.isEmpty(cartPaths)) {
            return Collections.emptyMap();

        }

        return cartPaths.stream()
            .collect(Collectors.groupingBy(CartPath::getProdNo, Collectors.toList()));
    }
}
