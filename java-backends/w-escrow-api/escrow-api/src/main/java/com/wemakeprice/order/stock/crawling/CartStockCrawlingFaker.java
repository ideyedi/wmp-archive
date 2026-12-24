package com.wemakeprice.order.stock.crawling;

import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import org.springframework.util.CollectionUtils;

/**
 * 장바구니 재고를 크롤링하는 비회원 유저에게 가짜 재고값을 준다
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class CartStockCrawlingFaker {

    private final StockFakeDecider fakeDecider;
    private final StockFakeGenerator fakeGenerator;

    public void fakeProductStockIfCrawling(boolean isMember, List<CartShipPolicyNo> rtnCartList) {
        if (CollectionUtils.isEmpty(rtnCartList)) {
            return;
        }

        if (fakeDecider.passOnCart(isMember)) {
            return;
        }

        rtnCartList.stream()
                .flatMap(cartShipPolicyNo -> cartShipPolicyNo.getCartList().stream())
                .filter(Objects::nonNull)
                .flatMap(cart -> cart.getCartOption().stream())
                .filter(Objects::nonNull)
                .forEach(cartOption -> {
                    if (fakeDecider.passOnCart(isMember, cartOption.getStockCount())) {
                        return;
                    }
                    cartOption.setStockCount(fakeGenerator.generateFakeStockOnCart());
                });
    }
}
