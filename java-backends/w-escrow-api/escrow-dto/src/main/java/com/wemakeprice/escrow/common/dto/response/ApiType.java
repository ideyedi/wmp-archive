package com.wemakeprice.escrow.common.dto.response;

import lombok.Getter;

public enum ApiType {

    ADDRESS("address"),
    ANALYSIS_LOG("analysisLog"),
    ASSIST("assist"),
    COUPON("coupon"),
    DEAL("deal"),
    FRONT("front"),
    FRONT_PARTNER("frontPartner"),
    F_DEAL("fdeal"),
    MAIL("mail"),
    MEMBER("member"),
    MESSAGE("message"),
    PARTNER("partner"),
    PAYMENT("payment"),
    POINT("pointApi"),
    PRODUCT("prod"),
    PROMOTION("promotion"),
    REVIEW("reviewApi"),
    SHIPPING("shipping"),
    V_SHIPPING("vShipping"),
    ANALYTICS_MKT("analyticsMkt"),
    MARS_CLIENT("marsClient"),
    TICKET_SERVICE("ticketService"),
    ESCROW_EXT("escrowExt")
    ;

    @Getter
    private final String id;

    ApiType(String id) {
        this.id = id;
    }
}
