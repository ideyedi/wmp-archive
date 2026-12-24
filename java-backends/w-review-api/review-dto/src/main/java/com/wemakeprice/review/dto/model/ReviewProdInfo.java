package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import org.apache.ibatis.type.Alias;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api("상품 상세에 출력하는 전체 구매후기 개수와 만족도 평점 집계 테이블")
@Alias("reviewProdInfo")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class ReviewProdInfo implements Serializable{
    private static final long serialVersionUID = 4072842284974950027L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 ID", required = true)
    private Long prodNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "딜 ID", required = true)
    private Long dealNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품에 대한 구매후기의 평점 평균(상품 + 배송). DB 값이 아닌 계산 결과.", required = true)
    private Float avgTotalPoint;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품에 누적된 포토후기의 개수. 선착순 포토 포인트 재적립을 막기 위한 구분 용도. 추가는 되나 감소는 안된다(예외 - 포인트 미적립에 의한 롤백일 경우에는 감소가 가능)", required = true)
    private Integer photoCount = 0;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 + 배송에 대한 점수 총합", required = true)
    private Long totalPoint = 0L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품에 대한 점수 총합", required = true)
    private Long orderTotalPoint = 0L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "배송에 대한 점수 총합", required = true)
    private Long shipTotalPoint = 0L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품에 대한 점수", required = true)
    private int orderPoint = 0;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "배송에 대한 점수", required = true)
    private int shipPoint = 0;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품/딜에 대한 구매후기의 개수", required = true)
    private Integer totalReviewCount = 0;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "승계 상품에 대한 레거시 구매후기 작성 건수")
    private Integer legacyReviewCount = 0;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "삭제여부", required = true)
    private String delYn;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "생성일시", required = true)
    private String regDate;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "수정일시", required = true)
    private String modifyDate;

    @JsonProperty
    @ApiModelProperty(notes = "포인트 적립 사용 여부<br/>true - 포인트 적립 사용<br/>false - 포인트 적립 미사용(default : false)")
    private boolean usePointSave = false;

    @JsonProperty
    @ApiModelProperty(notes = "SNS 공유 기능의 사용 on/off (true - SNS 공유 기능 사용, false - SNS 공유 기능 미사용)")
    private boolean useSnsShare = false;

    /**
     * 구매후기 노출 제한 상품이 있는지 판별하기 위한 플래그
     */
    private boolean includedDisplayRestrictionProduct = false;

    public ReviewProdInfo(Long prodNo) {
        this.prodNo = prodNo;
    }

    public ReviewProdInfo() {
    }
}
