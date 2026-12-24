package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import org.apache.ibatis.type.Alias;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 블라인드 요청 내역 테이블 모델 클래스")
@Alias("reviewBlindRequestDto")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class ReviewBlindRequestDto {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블라인드 요청 Seq", required = true)
    private Long blindSeq;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "대상이 되는 구매후기 Seq", required = true)
    private Long reviewSeq;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블라인드 요청 회사 ID", required = true)
    private String requestCompanyId = "";

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블라인드 요청 회사명", required = true)
    private String requestCompanyNm = "";

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "변경자 사번", required = true)
    private String empNo = "";

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "변경자 명", required = true)
    private String empNm = "";

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블라인드 요청 사유", required = true)
    private String blindReason = "";

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블라인드 반려 사유", required = true)
    private String reasonContent = "";

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블라인드 요청 승낙 여부. null or '' = 승인대기, y = 승인, n = 반려", required = true)
    private String approvalYn = "";

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "삭제 여부", required = true)
    private String delYn = "n";

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "등록일시", required = true)
    private String regDate;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "수정일시", required = true)
    private String modifyDate;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블라인드 상태 코드 ( 1:'미신청', 2:'신청', 3:'반려', 4:'승인', 5:'미신청'-반려상태에서 노출여부 Y로 수정한 경우 )")
    private Integer blindStatusCode;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블라인드 상태 명", required = true)
    private String blindStatusName;

    public ReviewBlindRequestDto(Long blindSeq) {
        this.blindSeq = blindSeq;
    }

    public ReviewBlindRequestDto() {}

}
