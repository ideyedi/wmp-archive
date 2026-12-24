package com.wemakeprice.escrow.support.wmember.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class MembershipPeriod {
    private long memberId;
    private Grade grade;
    private InnerGrade innerGrade;
    private String startDate;
    private String endDate;
}
