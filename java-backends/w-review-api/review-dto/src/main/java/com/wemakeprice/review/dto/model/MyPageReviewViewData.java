package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2016. 7. 20..
 */
@Data
@Api(description = "구매후기 페이지 뷰 데이터 API")
public class MyPageReviewViewData implements Serializable {

    private static final long serialVersionUID = 6712100081953762184L;

    // 경고문구 리스트.
    @JsonProperty
    @ApiModelProperty(notes = "경고문구 리스트")
    private List<Dialog> dialogList;

    // 가능한 액션 리스트.
    @JsonProperty
    @ApiModelProperty(notes = "가능한 액션 리스트")
    private List<ActionLink> actionLinkList;

    @JsonProperty
    @ApiModelProperty(notes = "선택형 옵션 리스트")
    private List<SelectorItemGroup> selectorItemGroupList;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "마이페이지 구매후기 리스트", required = true)
    private MyPageReviewList reviewList;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "게시 중단 정보", required = true)
    private GuideContent blockContent;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기 메뉴의 상단 대시보드 데이터")
    private ReviewDashBoard reviewDashBoard = new ReviewDashBoard();

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "SNS 공유 기능의 사용 on/off (true - SNS 공유 기능 사용, false - SNS 공유 기능 미사용)", required = true)
    private boolean useSnsShare;

    public MyPageReviewViewData() {
        this.dialogList = new ArrayList<>();
        this.actionLinkList = new ArrayList<>();
        this.selectorItemGroupList = new ArrayList<>();
    }
}
