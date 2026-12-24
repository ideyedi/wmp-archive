package com.wemakeprice.escrow.common.dto.common;

import io.swagger.annotations.Api;
import lombok.Data;

import java.util.List;

/**
 * Created by dhyoo on 2017. 6. 30..
 */
@Data
@Api(description = "주문서쿠폰정보배송정책")
public class ShipAddressResponse
{

    private List<ShipAddressDto> shipAddressList;
    private String shipAddressListSize;

    /** FRONT 사용하는 정보 시작 **/
    // URL정보
    private String staticUrl;
    private String jsUrl;
    private String cssUrl;

    private String callBackScript;
    private String query;
    private boolean IsSetDomin;

    private String includeBasicAddrYn;
    /** FRONT 사용하는 정보 종료 **/
}
