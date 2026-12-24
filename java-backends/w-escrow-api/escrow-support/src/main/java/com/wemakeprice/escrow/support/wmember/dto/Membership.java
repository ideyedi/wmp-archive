package com.wemakeprice.escrow.support.wmember.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Membership {
    private long memberId;
    private Grade grade;
    private InnerGrade innerGrade;
    private String createdAt;

    @Override
    public String toString() {
        return "Membership{" +
            "memberId=" + memberId +
            ", grade='" + grade + '\'' +
            ", innerGrade='" + innerGrade + '\'' +
            ", createAt='" + createdAt + '\'' +
            '}';
    }
}