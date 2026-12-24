package com.wemakeprice.escrow.api.service.wstyle;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.order.product.Products;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;

import java.util.ArrayList;
import java.util.List;

public class WStyleProdValidatorTest {
    @Rule
    public ExpectedException expectedException = ExpectedException.none();

    @Test
    public void testValidateForOrder() {
        //given
        HttpRequestHelper.createWStyleAppRequest();
        WStyleProdValidator validator = new WStyleProdValidator();
        OrderRequest orderRequest = createOrderRequest(10, 0);

        //when
        validator.validateForOrder(orderRequest);


        //then
    }

    @Test
    public void testValidateForOrderWhenNormalProductRequest() {
        //given
        HttpRequestHelper.createWeMakePriceAppRequest();
        WStyleProdValidator validator = new WStyleProdValidator();
        OrderRequest orderRequest = createOrderRequest(0, 10);

        //when
        validator.validateForOrder(orderRequest);


        //then
    }

    @Test
    public void testValidateForOrderWhenWStyleRequestWithNormalProduct() {
        //given
        HttpRequestHelper.createWStyleAppRequest();
        WStyleProdValidator validator = new WStyleProdValidator();
        OrderRequest orderRequest = createOrderRequest(10, 1);

        //expect
        expectedException.expect(InvalidRequestParameterException.class);
        expectedException.expectMessage("구매가 불가한 상품이 포함되어 있습니다. 상품명 :");

        //when
        validator.validateForOrder(orderRequest);


        //then
    }

    private OrderRequest createOrderRequest(int wstyleSize, int normalProdSize) {
        OrderRequest orderRequest = new OrderRequest();

        List<Prod> products = new ArrayList<>();
        for (int i = 0; i < wstyleSize; i++) {
            products.add(createProd(i,"W스타일상품", Cart.CartType.WST));
        }
        for (int i = 0; i < normalProdSize; i++) {
            products.add(createProd(i + wstyleSize,"일반상품", Cart.CartType.NORMAL));
        }

        orderRequest.setProducts(Products.create(products));
        return orderRequest;
    }

    private Prod createProd(int prodNo, String prodNm, Cart.CartType cartType) {
        Prod prod = new Prod();
        Basic basic = new Basic();
        basic.setProdNo(prodNo);
        basic.setProdNm(prodNm + prodNo);
        basic.setMallType(cartType.name());
        prod.setBasic(basic);
        return prod;
    }
}