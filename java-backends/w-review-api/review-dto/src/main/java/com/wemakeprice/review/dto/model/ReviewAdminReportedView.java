package com.wemakeprice.review.dto.model;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.Api;
import lombok.Data;

@Data
@Api("어드민 신고된 구매후기 리스트 출력 정보")
public class ReviewAdminReportedView implements Serializable {
    private static final long serialVersionUID = -735789673894279789L;

    private ReviewAdminReportPo data;
}
