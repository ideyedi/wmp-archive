package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.order.production.PurchaseMart;
import com.wemakeprice.green.web.client.header.WmpAppName;
import org.jetbrains.annotations.NotNull;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class OrderLogicUtilTest {
    @Test
    public void testAppNameWhenWStyleRequest(){
        //given
        HttpRequestHelper.createWStyleAppRequest();

        //when
        String actual = OrderLogicUtil.getAppName();

        //then
        assertThat(actual).isEqualTo(WmpAppName.W_Style);
    }

    @Test
    public void testAppNameWhenOtherRequest(){
        //given
        HttpRequestHelper.createWeMakePriceAppRequest();

        //when
        String actual = OrderLogicUtil.getAppName();

        //then
        assertThat(actual).isEqualTo(Constants.ORDER_SHROT_APP_NM_WMP);
    }

    @Test
    public void testOrderTypeWhenWStyleRequest(){
        //given
        HttpRequestHelper.createWStyleAppRequest();
        PurchaseMart purchaseMart = createPurchaseWithBranchId(null);

        //when
        String actual = OrderLogicUtil.getOrderType(purchaseMart);

        //then
        assertThat(actual).isEqualTo(Cart.CartType.WST.name());
    }

    @Test
    public void testOrderTypeWhenFreshRequest(){
        //given
        HttpRequestHelper.createWFreshAppRequest();
        PurchaseMart purchaseMart = createPurchaseWithBranchId(null);

        //when
        String actual = OrderLogicUtil.getOrderType(purchaseMart);

        //then
        assertThat(actual).isEqualTo(Purchase.OrderType.WFS.name());
    }

    @Test
    public void testOrderTypeWhenFreshMartRequest(){
        //given
        HttpRequestHelper.createWFreshAppRequest();
        PurchaseMart purchaseMart = createPurchaseWithBranchId("BranchId");

        //when
        String actual = OrderLogicUtil.getOrderType(purchaseMart);

        //then
        assertThat(actual).isEqualTo(Purchase.OrderType.MART.name());
    }


    @Test
    public void testOrderTypeWhenMartRequest(){
        //given
        HttpRequestHelper.createWeMakePriceAppRequest();
        PurchaseMart purchaseMart = createPurchaseWithBranchId("BranchId");

        //when
        String actual = OrderLogicUtil.getOrderType(purchaseMart);

        //then
        assertThat(actual).isEqualTo(Cart.CartType.MART.name());
    }

    @Test
    public void testOrderTypeWhenNormalRequest(){
        //given
        HttpRequestHelper.createWeMakePriceAppRequest();
        PurchaseMart purchaseMart = createPurchaseWithBranchId("");

        //when
        String actual = OrderLogicUtil.getOrderType(purchaseMart);

        //then
        assertThat(actual).isEqualTo(Cart.CartType.NORMAL.name());
    }

    @NotNull
    private PurchaseMart createPurchaseWithBranchId(String branchId) {
        PurchaseMart purchaseMart = new PurchaseMart();
        purchaseMart.setBranchId(branchId);
        return purchaseMart;
    }


}