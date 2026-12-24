package com.wemakeprice.order.adaptor.v1.ordersheet.product;

import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.adaptor.v1.ordersheet.OrderReferrerPage;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.UserClassifyType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderSheetProductRequest {
    //request
    private String sessionId;
    private long cartPathNo;
    private long cartNo;
    private long mid;
    private OrderReferrerPage orderReferrerPage;
    private UserAgentType userAgentType;

    //user
    private boolean adult;
    private boolean businessMember;
    private UserClassifyType userClassifyType;
    private String baseShipAddr1;
    private String baseShipRoadNmAddr1;
    private String baseShipZipcode;
    private Integer userType;
}