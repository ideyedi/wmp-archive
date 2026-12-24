package com.wemakeprice.escrow.support.coupon;

import com.wemakeprice.green.web.client.header.UserAgentType;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Data
public class RemoteBenefitRequest {
    private long mid;
    private UserAgentType agentType;
    private String isCart = "";
    private String isCard = "";
    private Long channelId;
    private List<RemoteBenefitProd> benefitForOrderByProdSetDtoList;
    private List<String> exceptCommissionProdNoList;
    private List<String> allDealNoList;
    private List<String> allPromoNoList;
    private long startProdNo;
    private long endProdNo;
    private Long issueNo;
    private Integer couponNo;
    private Integer discountNo;
    private String directVisitCouponYn;
    private String appName;

    public static RemoteBenefitRequest create(Long issueNo, Integer couponNo, List<RemoteBenefitProd> remoteBenefitProds) {
        RemoteBenefitRequest request = new RemoteBenefitRequest();
        request.setIssueNo(issueNo);
        request.setCouponNo(couponNo);
        request.setBenefitForOrderByProdSetDtoList(remoteBenefitProds);
        return request;
    }

    public static RemoteBenefitRequest create(Long issueNo, Integer couponNo, Integer discountNo, List<RemoteBenefitProd> remoteBenefitProds) {
        RemoteBenefitRequest request = create(issueNo, couponNo, remoteBenefitProds);
        request.setDiscountNo(discountNo);
        return request;
    }
}










