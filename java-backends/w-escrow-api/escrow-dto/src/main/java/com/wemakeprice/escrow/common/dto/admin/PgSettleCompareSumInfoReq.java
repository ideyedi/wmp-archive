package com.wemakeprice.escrow.common.dto.admin;


import lombok.Data;

@Data
public class PgSettleCompareSumInfoReq {
    private String pgKind;
    private String schStartDt;
    private String schEndDt;
    private String serverType = System.getProperty("spring.profiles.active").toUpperCase();
}
