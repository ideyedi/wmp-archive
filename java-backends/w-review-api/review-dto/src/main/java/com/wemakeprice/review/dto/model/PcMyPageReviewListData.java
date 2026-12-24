package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.RegistBenefitGuide;
import com.wemakeprice.review.dto.model.ReviewDashBoard;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "마이페이지 > 구매후기 목록 리스트")
public class PcMyPageReviewListData implements Serializable {
    private static final long serialVersionUID = -3765335342415142915L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "마이페이지 구매후기 리스트", required = true)
    private PcMyPageReviewList reviewList;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기 메뉴의 상단 대시보드 데이터")
    private ReviewDashBoard reviewDashBoard = new ReviewDashBoard();

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "SNS 공유 기능의 사용 on/off (true - SNS 공유 기능 사용, false - SNS 공유 기능 미사용)", required = true)
    private boolean useSnsShare;

    @JsonProperty
    @ApiModelProperty(notes = "포인트 적립 사용 여부<br/>true - 포인트 적립 사용<br/>false - 포인트 적립 미사용(default : false)")
    private boolean usePointSave = false;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기 등록 혜택 안내")
    private RegistBenefitGuide registBenefitGuide;

}
