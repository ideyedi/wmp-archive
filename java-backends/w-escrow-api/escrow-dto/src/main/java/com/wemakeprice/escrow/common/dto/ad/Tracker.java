package com.wemakeprice.escrow.common.dto.ad;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Setter
@Getter
public class Tracker {

    private String adImpressionUrl; // 광고 노출 url
    private String adClickUrl; // 광고 클릭 url
    private long timeout; // max timeout (단위: milliseconds)
}
