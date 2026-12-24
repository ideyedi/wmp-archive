package com.wemakeprice.order.api.v1.ordersheet.payment.wpay;

import java.util.List;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class WonderMidCondition {

    private final String platform;
    private final Long channelId;
    private final List<Long> prodNoList;
    private final List<Integer> lcateList;
    private final List<Integer> mcateList;
    private final List<Integer> scateList;
    private final List<Integer> dcateList;

    public WonderMidCondition(String platform, Long channelId, List<Long> prodNoList, List<Integer> lcateList, List<Integer> mcateList, List<Integer> scateList, List<Integer> dcateList) {
        this.platform = "MOBILE".equals(platform)  ? "모바일" : platform;
        this.channelId = channelId;
        this.prodNoList = prodNoList;
        this.lcateList = lcateList;
        this.mcateList = mcateList;
        this.scateList = scateList;
        this.dcateList = dcateList;
    }

    public static WonderMidCondition of(String platform, Long channelId, List<Long> prodNoList, List<Integer> lcateList, List<Integer> mcateList, List<Integer> scateList, List<Integer> dcateList) {
        return new WonderMidCondition(platform, channelId, prodNoList, lcateList, mcateList, scateList, dcateList);
    }
}
