package com.wemakeprice.escrow.api.service.order;

import com.wemakeprice.escrow.api.mapper.order.CartPathMapper;
import com.wemakeprice.escrow.common.dto.cart.CartPath;
import com.wemakeprice.escrow.common.dto.cart.CartResponse;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.support.discount.charge.ChargeDiscountAdaptor;
import com.wemakeprice.escrow.support.discount.charge.dto.CardChargeDiscountInfo;
import com.wemakeprice.order.cart.builder.CartBuilder;
import com.wemakeprice.order.cart.builder.CartResponseBuilder;
import com.wemakeprice.order.ordersheet.OrderSheetRequest;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.assertj.core.api.Java6Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;


@RunWith(MockitoJUnitRunner.class)
public class OrderSheetServiceTest {

    @InjectMocks
    private OrderSheetService orderSheetService;

    @Mock
    private ChargeDiscountAdaptor chargeDiscountAdaptor;

    @Mock
    private CartPathMapper cartPathMapper;

    @Test
    public void test_setChargeDiscount() throws Exception {

        OrderSheetRequest orderSheetRequest = new OrderSheetRequest();
        orderSheetRequest.setDirectChannelId("1235");

        CartResponse cartResponse = new CartResponse();
        cartResponse.setMid(12315);
        cartResponse.setCartListLength(1);
        cartResponse.setPurchaseProdType(new PurchaseProdType());
        cartResponse.setCartShipPolicyNoList(Lists.newArrayList(aCartShipPolicyNo(CartBuilder.aCart())));

        given(chargeDiscountAdaptor.getChargeDiscount(anyLong(), anyString())).willReturn(getCardChargeDiscountInfo());

        orderSheetService.setChargeDiscount(cartResponse, orderSheetRequest);
        assertThat(cartResponse.getChargeDiscountList()).isNotEmpty();
    }

    @Test
    public void test_updateCartPathOptPrice() {
        CartShipPolicyNo cartShipPolicyNo = new CartShipPolicyNo();
        cartShipPolicyNo.setCartList(Lists.newArrayList(CartBuilder.aCart().build()));
        CartResponse cartResponse = CartResponseBuilder.aCartResponse()
                .withCartShipPolicyNo(cartShipPolicyNo)
                .build();
        orderSheetService.updateCartPathOptPrice(cartResponse);
        verify(cartPathMapper, never()).updateCartPathOptPrice(cartResponse.getCartPathNo(), Lists.newArrayList(new CartPath()));
    }

    private Optional<List<CardChargeDiscountInfo>> getCardChargeDiscountInfo() {
        List<CardChargeDiscountInfo> cardChargeDiscountInfoList = Lists.newArrayList();

        cardChargeDiscountInfoList.add(CardChargeDiscountInfo.create("PRICE", 100, "W010", "KB국민카드", "INICIS", "wmp0000021", 0, 0));
        cardChargeDiscountInfoList.add(CardChargeDiscountInfo.create("RATE", 50, "W130", "신한카드", "INICIS", "wmp0000021", 0, 0));

        return Optional.of(cardChargeDiscountInfoList);
    }

    private CartShipPolicyNo aCartShipPolicyNo(CartBuilder... carts) {
        CartShipPolicyNo cartShipPolicyNo = new CartShipPolicyNo();
        cartShipPolicyNo.setCartList(
                Arrays.stream(carts)
                        .map(CartBuilder::build)
                        .collect(Collectors.toList())
        );
        return cartShipPolicyNo;
    }
}
