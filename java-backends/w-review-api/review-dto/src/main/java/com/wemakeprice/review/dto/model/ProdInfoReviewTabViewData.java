package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.ActionLink;
import com.wemakeprice.review.dto.model.Declaration;
import com.wemakeprice.review.dto.model.Dialog;
import com.wemakeprice.review.dto.model.SatisfactionInfo;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "상품 상세 구매후기 탭 뷰 API")
public class ProdInfoReviewTabViewData implements Serializable {
    private static final long serialVersionUID = 7528716219981906306L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "가능한 액션 리스트", required = true)
    private List<ActionLink> actionLinkList;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "문구 리스트", required = true)
    private List<Dialog> dialogList;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "신고하기 작성 창 정보", required = true)
    private Declaration declaration;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 리스트", required = true)
    private ProdInfoReviewList reviewList;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "전체 평점 및 별점 별 구매후기 개수", required = true)
    private SatisfactionInfo satisfactionInfo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "SNS 공유 기능의 사용 on/off (true - SNS 공유 기능 사용, false - SNS 공유 기능 미사용)", required = true)
    private boolean useSnsShare;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "포토 구매후기 전체 카운트", required = true)
    private int photoTotalCount;
}
