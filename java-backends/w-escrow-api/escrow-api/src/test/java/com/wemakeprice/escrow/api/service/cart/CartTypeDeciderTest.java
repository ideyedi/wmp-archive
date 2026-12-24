package com.wemakeprice.escrow.api.service.cart;

import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class CartTypeDeciderTest {
    @Test
    public void test_decideCartType_W스타일앱요청이_아닐때(){
        //given
        CartTypeDecider cartTypeDecider = new CartTypeDecider();
        List<Prod> prodList = new ArrayList<>();
        boolean isWStyleAppRequest = false;

        //when
        Cart.CartType actual = cartTypeDecider.decideCartType(prodList, isWStyleAppRequest);

        //then
        assertThat(actual).isNull();
    }

    @Test
    public void test_decideCartType_W스타일앱요청일때(){
        //given
        CartTypeDecider cartTypeDecider = new CartTypeDecider();
        List<Prod> prodList = createProdWith(Cart.CartType.WST);

        boolean isWStyleAppRequest = true;

        //when
        Cart.CartType actual = cartTypeDecider.decideCartType(prodList, isWStyleAppRequest);

        //then
        assertThat(actual).isEqualTo(Cart.CartType.WST);
    }

    @Test
    public void test_decideCartType_W스타일앱요청인데_일반상품인경우(){
        //given
        CartTypeDecider cartTypeDecider = new CartTypeDecider();
        List<Prod> prodList = createProdWith(Cart.CartType.NORMAL);

        boolean isWStyleAppRequest = true;

        //when
        Cart.CartType actual = cartTypeDecider.decideCartType(prodList, isWStyleAppRequest);

        //then
        assertThat(actual).isNull();
    }

    private List<Prod> createProdWith(Cart.CartType cartType){
        List<Prod> prodList = new ArrayList<>();
        Prod prod = new Prod();
        Basic basic = new Basic();
        basic.setMallType(cartType.name());
        prod.setBasic(basic);
        prodList.add(prod);

        return prodList;
    }
}
