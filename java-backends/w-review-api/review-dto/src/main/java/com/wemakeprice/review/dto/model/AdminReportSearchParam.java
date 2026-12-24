package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import org.apache.ibatis.type.Alias;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api("구매후기 어드민 신고된 구매후기 출력에 필요한 인자")
@Alias("adminReportSearchParam")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class AdminReportSearchParam implements Serializable{
    private static final long serialVersionUID = -5072925078396389732L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "로그인 유저 empNo", required = true)
    private String empNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "작성기간 시작(ex - '20160101')", required = true)
    private String startDate;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "작성기간 끝(ex - '20160101')", required = true)
    private String endDate;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "신고유형코드", required = true)
    private Integer reportTypeCd;

    @JsonProperty
    @ApiModelProperty(notes = "상세검색(null or '' or '0' = all, '1' = 신고자 mid, '2' = prodNo, '3' = reviewMId, '4' = 신고번호, '5' = 후기번호")
    private Integer searchKey;

    @JsonProperty
    @ApiModelProperty(notes = "검색 값")
    private String searchValue;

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
    @ApiModelProperty(notes = "엑셀 다운로드 여부(null or '' or '0' = 엑셀 아님, '1' = 엑셀 다운로드)")
    private Integer excel;

    @JsonProperty
    @ApiModelProperty(notes = "전시 상태(null or '' or '0' = all, '1' = 노출, '2' = 삭제, '3' = 블라인드")
    private Integer viewStatus;
}
