package com.wemakeprice.escrow.domain.order.create;

import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.escrow.common.dto.user.UserAddressUpdateParam;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class orderCreatePostProcessorDelegatorTest {

    @InjectMocks
    OrderCreatePostProcessDelegator orderCreatePostProcessorDelegator;

    @Mock
    UserInfoService userInfoService;

    @Test
    public void convertUserAddressUpdateParamReceiverNameTest() {
        // given
        ShippingAddress shippingAddress = new ShippingAddress();
        shippingAddress.setReceiverName("홍길동");
        shippingAddress.setZipcode("22233");
        shippingAddress.setRoadAddr1("서울 강남구 테헤란로 620");
        shippingAddress.setRoadAddr2("미래에셋");

        // when
        UserAddressUpdateParam userAddressUpdateParam = orderCreatePostProcessorDelegator.convertUserAddressUpdateParam(shippingAddress);

        // then
        assertThat(userAddressUpdateParam.getReceiverName()).isEqualTo(shippingAddress.getReceiverName());
    }

    @Test
    public void convertUserAddressUpdateParamShippingAddressEmptyTest() {
        // given
        ShippingAddress shippingAddress = new ShippingAddress();

        // when
        UserAddressUpdateParam userAddressUpdateParam = orderCreatePostProcessorDelegator.convertUserAddressUpdateParam(shippingAddress);

        // then
        assertThat(userAddressUpdateParam.getReceiverName()).isNull();
    }

    @Test
    public void convertUserAddressUpdateParamPhoneTest() {
        // given
        ShippingAddress shippingAddress = new ShippingAddress();
        shippingAddress.setReceiverName("홍길동");
        shippingAddress.setZipcode("22233");
        shippingAddress.setRoadAddr1("서울 강남구 테헤란로 620");
        shippingAddress.setRoadAddr2("미래에셋");
        shippingAddress.setPhone("0101112222");

        // when
        UserAddressUpdateParam userAddressUpdateParam = orderCreatePostProcessorDelegator.convertUserAddressUpdateParam(shippingAddress);

        // then
        String expectedPhone  = "010-111-2222";
        assertThat(userAddressUpdateParam.getShipMobileNo()).isEqualTo(expectedPhone);
    }
}