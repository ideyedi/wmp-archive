package com.wemakeprice.escrow.api.service.appPlatform;

import com.wemakeprice.escrow.api.util.AppPlatformUtils;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.order.AppPlatform;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class AppPlatformUtilsTest {
    @Test
    public void testIsNotWStyleAppRequest() {

        //given
        String appVersion = "5.21.0";
        String userAgentType = "APP";
        String appName = "WeMakePrice";

        //when
        AppPlatform  appPlatform = AppPlatformUtils.getAppPlatform(userAgentType, appVersion, appName);

        boolean actual = appPlatform.isWStyleAppRequest();

        //then
        assertThat(actual).isFalse();

    }

    @Test
    public void testIsWStyleAppRequest() {

        //given
        String userAgentType = "APP";
        String appVersion = "5.21.0";
        String appName = "WStyle";

        //when
        AppPlatform  appPlatform = AppPlatformUtils.getAppPlatform(userAgentType, appVersion, appName);

        boolean actual = appPlatform.isWStyleAppRequest();

        //then
        assertThat(actual).isTrue();

    }

    @Test
    public void testDecideCartTypeForMart() {
        //given
        String branchId = "testBranchId";
        AppPlatform appPlatform = AppPlatform.WMP;

        //when
        Cart.CartType actual = appPlatform.decideCartType(branchId);

        //then
        assertThat(actual).isEqualTo(Cart.CartType.MART);
    }

    @Test
    public void testDecideCartTypeForWmp() {
        //given
        String branchId = "";
        AppPlatform appPlatform = AppPlatform.WMP;

        //when
        Cart.CartType actual = appPlatform.decideCartType(branchId);;

        //then
        assertThat(actual).isEqualTo(Cart.CartType.NORMAL);
    }

    @Test
    public void testDecideCartTypeForWStyle() {
        //given
        String branchId = "";
        AppPlatform appPlatform = AppPlatform.WSTYLE;

        //when
        Cart.CartType actual = appPlatform.decideCartType(branchId);;

        //then
        assertThat(actual).isEqualTo(Cart.CartType.WST);
    }

}