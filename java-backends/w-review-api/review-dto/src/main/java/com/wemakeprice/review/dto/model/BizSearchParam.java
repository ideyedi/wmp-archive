package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import org.apache.ibatis.type.Alias;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api("비즈 검색을 위한 인자 모델")
@Alias("bizSearchParam")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class BizSearchParam implements Serializable{
    private static final long serialVersionUID = 3621879019887594458L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "로그인 유저 mId", required = true)
    private Long mId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "업체 ID", required = true)
    private String companyId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "작성기간 시작(ex - '20160101')", required = true)
    private String startDate;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "작성기간 끝(ex - '20160101')", required = true)
    private String endDate;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "검색 값")
    private String saleStatus;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블라인드 신청 상태 'ALL' = 전체, 'Y' = 블라인드 신청 상태, 'N' = 블라인드 신청이 아닌 상태", required = true)
    private String blindRequestStatus;

    @JsonProperty
    @ApiModelProperty(notes = "상세검색(null or '' or '0' = all, '1' = prodNo, '2' = 작성자 mid, '3' = orderNo")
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

}
