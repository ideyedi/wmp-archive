package com.wemakeprice.escrow.common.model;

import lombok.Getter;

@Getter
public enum TicketLinkType {

    INTERNAL,   // 내부티켓
    PARTNER,    // 외부티켓
    DIRECT,     // 직접연동
    EXTERNAL    // 외부연동
    ;
}
