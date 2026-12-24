package com.wemakeprice.escrow.common.dto.admin;

import lombok.Data;

@Data
public class DailyPgInfoReq {
    private String seq;
    private String userId;
    private String title;
    private String content;
    private String schStartDt;
    private String schEndDt;
    private String schValue;
}

