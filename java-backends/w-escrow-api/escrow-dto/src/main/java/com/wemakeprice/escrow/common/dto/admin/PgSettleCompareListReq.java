package com.wemakeprice.escrow.common.dto.admin;


import lombok.Data;

@Data
public class PgSettleCompareListReq {
    private String schType;
    private String schValue;
}
