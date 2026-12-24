package com.wemakeprice.escrow.common.dto.admin;

import lombok.Data;

import java.util.List;

@Data
public class PgCompareReq {

    private String schStartDt;
    private String schEndDt;
    private String pgKind;
    private String divisionBusiness;
    private String paymentMethodCd;
    private String differentType;
    private String paymentStatus;
    private String isCash;
    private List<String> pgOids;
}
