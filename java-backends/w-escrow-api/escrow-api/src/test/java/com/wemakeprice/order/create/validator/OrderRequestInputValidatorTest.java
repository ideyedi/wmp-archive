package com.wemakeprice.order.create.validator;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.mart.adaptor.RemoteBranchType;
import com.wemakeprice.order.create.validator.input.CouponInputValidator;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder.anOrderRequest;
import static org.assertj.core.api.Java6Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class OrderRequestInputValidatorTest {
    @InjectMocks
    private OrderRequestInputValidator validator;

    @Mock
    private CouponInputValidator couponInputValidator;

    @Before
    public void setup() {
        HttpRequestHelper.createWeMakePriceAppRequest();
    }

    @Test
    public void testValidate() {

        OrderRequest request = normal();

        validator.validate(request);

        verify(couponInputValidator).validate(request);
    }

    @Test
    public void testValidate_보내는사람_18자() {
        OrderRequest request = normal();
        request.getPurchase().setSenderNm("18자입력0000000000000");

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5037.getMessage());
    }

    @Test
    public void testValidate_보내는사람_입력불가() {
        OrderRequest request = normal();
        request.getPurchase().setSenderNm("입력불가문자포함~▒");

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5038.getMessage());

        //입력가
        request.getPurchase().setSenderNm("~!@#%★○●◎△");
        validator.validate(request);
    }

    @Test
    public void testValidate_받는사람_21자입력() {

        OrderRequest request = normal();
        request.getShippingAddress().setReceiverName("20자초과0000011111000001");

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5039.getMessage());
    }

    @Test
    public void testValidate_받는사람_입력불가() {

        OrderRequest request = normal();
        request.getShippingAddress().setReceiverName("입력불가문자포함~▒");

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5040.getMessage());
    }

    @Test
    public void testValidate_연락처_13자리() {

        OrderRequest request = normal();
        request.getShippingAddress().setPhone("0119000999900");

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5041.getMessage());
    }

    @Test
    public void testValidate_연락처_입력불가문() {

        OrderRequest request = normal();
        request.getShippingAddress().setPhone("011-9000-0");

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5042.getMessage());
    }

    @Test
    public void testValidate_주소_자리수() {

        OrderRequest request = normal();
        request.getShippingAddress().setAddr2("");

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5043.getMessage());
    }

    @Test
    public void testValidate_주소_도로명_상세주소_미일치() {

        OrderRequest request = normal();
        request.getShippingAddress().setRoadAddr2("도로명주소존재");
        request.getShippingAddress().setAddr2("A");
        request.getShippingAddress().setRoadAddr2("B");

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5243.getMessage());
    }

    @Test
    public void testValidate_배송요청사항_50자초과() {

        OrderRequest request = normal();
        request.getShippingAddress().setMessage("50자초과메세지_111111111111111111111111111111111111100000");

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5045.getMessage());
    }

    @Test
    public void testValidate_배송요청사항_입력불가문자() {

        OrderRequest request = normal();
        request.getShippingAddress().setMessage("▒집앞");

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5046.getMessage());
    }


    @Test
    public void testValidate_새벽배송이_아니면_검사안함() {
        OrderRequest request = normal();
        request.getShippingAddress().setBranchType(null);
        request.getShippingAddress().setDoorAccess("PW");
        request.getShippingAddress().setDoorAccessExtra("▒#1234#");
    }

    @Test
    public void testValidate_출입방법정보_50자초과() {

        OrderRequest request = normal();
        request.getShippingAddress().setBranchType(RemoteBranchType.D.name());
        request.getShippingAddress().setMessageCd("SHIP03");
        request.getShippingAddress().setDoorAccess("PW");
        request.getShippingAddress().setDoorAccessExtra("50자초과메세지_111111111111111111111111111111111111100000");

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5256.getMessage());
    }

    @Test
    public void testValidate_출입방법정보_입력불가문자() {

        OrderRequest request = normal();
        request.getShippingAddress().setBranchType(RemoteBranchType.D.name());
        request.getShippingAddress().setMessageCd("SHIP03");
        request.getShippingAddress().setDoorAccess("PW");
        request.getShippingAddress().setDoorAccessExtra("▒#1234#");

        assertThatThrownBy(() -> validator.validate(request))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5257.getMessage());
    }

    private OrderRequest normal() {
        OrderRequest request = anOrderRequest().build();
        ShippingAddress shippingAddress = new ShippingAddress();
        shippingAddress.setReceiverName("받는사람");
        shippingAddress.setPhone("01000000000");
        shippingAddress.setAddr2("상세주소");
        shippingAddress.setRoadAddr1("도로명1");
        shippingAddress.setRoadAddr2("상세주소");
        request.setShippingAddress(shippingAddress);
        return request;
    }

}