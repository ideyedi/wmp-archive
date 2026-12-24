package com.wemakeprice.order.adaptor.v1.ordersheet.product;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ServiceTermsResponse {
    private String transType;

    private String partnerId;

    private String partnerNm;
    //OP : 배송방법(해외구매대행-택배배송)
    //OD : 배송방법(해외구매대행-직접배송)
    //KP : 배송방법(택배배송)
    //KD : 배송방법(직접배송)

    private String shipMethod;

    private String showType;
}
