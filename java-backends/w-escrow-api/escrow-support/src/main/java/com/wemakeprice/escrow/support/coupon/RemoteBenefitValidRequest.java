package com.wemakeprice.escrow.support.coupon;

import com.wemakeprice.green.web.client.header.UserAgentType;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Data
public class RemoteBenefitValidRequest {
    private long mid;
    private Long channelId;
    private UserAgentType agentType;
    private List<RemoteBenefitRequest> benefitForOrderSetDtoList;
    private String validDtYn;
    private String directVisitCouponYn;
    private String appName;
}










