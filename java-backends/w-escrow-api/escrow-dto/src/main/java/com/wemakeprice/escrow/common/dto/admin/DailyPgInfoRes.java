package com.wemakeprice.escrow.common.dto.admin;

import lombok.Data;

@Data
public class DailyPgInfoRes {
    private String seq;
    private String title;
    private String content;
    private String regNm;
    private String regDt;
    private String chgNm;
    private String chgDt;
}
