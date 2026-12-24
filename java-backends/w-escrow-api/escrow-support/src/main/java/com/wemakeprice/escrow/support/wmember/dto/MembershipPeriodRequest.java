package com.wemakeprice.escrow.support.wmember.dto;

import lombok.Getter;
import lombok.Setter;

public class MembershipPeriodRequest {
    @Getter
    private final String createBy = "escrow-api";

    @Getter
    @Setter
    private InnerGrade innerGrade;
    @Getter
    @Setter
    private String startDate;
    @Getter
    @Setter
    private String endDate;
}
