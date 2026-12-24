package com.wemakeprice.escrow.common.dto.deal;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Setter
@Getter
public class ShipGuide {

    private String text; // 노출문구 (PC,MWEB: 텍스트, APP: HTML)
    private Integer sendDay; // 발송일 (0: 오늘 발송, 1: 오늘 +1일(내일) 발송)
    private Boolean newLine; // ShipGuide_v1 에서만 사용
}
