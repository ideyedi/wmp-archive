package com.wemakeprice.order.adaptor.v1.ordersheet.product;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GlobalPartnerResponse {
    //업체명
    private String businessNm;
    //국가
    private String countryNm;
    //고객문의 전화번호
    private String infoCenter;
}
