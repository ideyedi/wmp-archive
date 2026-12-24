package com.wemakeprice.order.adaptor.v1.ordersheet.user;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class OrderSheetUserRequest {
    //request
    private long mid;
    private String sessionId;
    private long cartNo;
}