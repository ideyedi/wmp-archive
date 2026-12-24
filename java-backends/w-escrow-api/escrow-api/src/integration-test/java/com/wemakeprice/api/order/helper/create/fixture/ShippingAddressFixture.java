package com.wemakeprice.api.order.helper.create.fixture;

import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;

public class ShippingAddressFixture {
    private ShippingAddressFixture() {
    }

    public static ShippingAddress basic() {
        ShippingAddress result = new ShippingAddress();
        result.setReceiverName("받는분");
        result.setZipcode("06164");
        result.setAddr1("서울특별시 강남구 삼성동 159");
        result.setAddr2("코엑스인터콘티넨탈서울");
        result.setRoadAddr1("서울특별시 강남구 봉은사로 524 (삼성동)");
        result.setRoadAddr2("코엑스인터콘티넨탈서울");
        result.setPhone("01041629999");
        result.setMessageCd("SHIP01");
        result.setMessage("부재시 경비실에 맡겨주세요.");
        result.setSafetyNoUseYn("Y");
        result.setBaseAddrRegYn("N");
        result.setShipAreaType("NORMAL");
        return result;
    }

    public static ShippingAddress safetyNoUseN() {
        ShippingAddress shippingAddress = ShippingAddressFixture.basic();
        shippingAddress.setSafetyNoUseYn("N");
        return shippingAddress;
    }
}
