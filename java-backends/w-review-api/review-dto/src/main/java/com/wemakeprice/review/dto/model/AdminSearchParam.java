package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;

@Data
@Api("구매후기 어드민 리스트 출력에 필요한 인자")
@Alias("adminSearchParam")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AdminSearchParam implements Serializable {
    private static final long serialVersionUID = 2578929107108255578L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "로그인 유저 empNo", required = true)
    private String empNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "로그인 유저 empNm", required = true)
    private String empNm;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "작성기간 시작(ex - '20160101')", required = true)
    private String startDate;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "작성기간 끝(ex - '20160101')", required = true)
    private String endDate;

    @JsonProperty
    @ApiModelProperty(notes = "인입 채널(null or 0 = all, 1 = PC, 2 = APP, 3 = MOBILE")
    private Integer userAgent = 0;

    @JsonProperty
    @ApiModelProperty(notes = "전시 상태(null or 0 = all, 1 = 노출, 2 = 삭제, 3 = 블라인드, 4 = 노출중지")
    private Integer viewStatus = 0;

    @JsonProperty
    @ApiModelProperty(notes = "신고 사유(null or 0 = all, 1 = 욕설 또는 비방, 2 = 부적절한 홍보/광고, 3 = 음란성, 4 = 저작권 침해")
    private Integer reportType = 0;

    @JsonProperty
    @ApiModelProperty(notes = "신고 여부 - ALL, Y, N")
    private String reportStatus = "ALL";

    @JsonProperty
    @ApiModelProperty(notes = "블라인드 신청 여부 ALL, Y, N")
    private String blindRequestStatus = "ALL";

    @JsonProperty
    @ApiModelProperty(notes = "작성자mId(null or 0 = all) 상세 검색 5일 경우 reviewUserId 를 통해서 mid 할당")
    private Long reviewMId = 0L;

    @JsonProperty
    @ApiModelProperty(notes = "상세검색(null or 0 = all, 1 = prodNo, 2 = companyId, 3 = reviewUserId, 4 = reviewSeq, 5 = orderNo, 6 = nickName, 7 = gcateCd(추후 변경)")
    private Integer searchKey = 0;

    @JsonProperty
    @ApiModelProperty(notes = "검색 값")
    private String searchValue;

    @JsonProperty
    @ApiModelProperty(notes = "조회 조건 (1 = 구매후기 등록일자, 2 = 블라인드신청일자 ")
    private Integer searchDateType;

    @JsonProperty
    @ApiModelProperty(notes = "현재 페이지")
    private Integer page;

    @JsonProperty
    @ApiModelProperty(notes = "페이지당 출력 개수")
    private Integer limit;

    @JsonProperty
    @ApiModelProperty(notes = "쿼리에서의 limit start")
    private Integer startLimit;

    @JsonProperty
    @ApiModelProperty(notes = "엑셀 다운로드 여부(null or 0 = 엑셀 아님, 1 = 엑셀 다운로드)")
    private Integer excel;

    @JsonProperty
    @ApiModelProperty(notes = "토픽명")
    private String topicName;
}
