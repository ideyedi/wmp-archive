package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Api(description = "어드민 관리화면에서 상세를 통해 수정을 진행할 때 넘어오는 파라미터")
public class ReviewAdminModifyParam {

    @ApiModelProperty(notes = "구매후기 번호", required = true)
    private Long reviewSeq;

    @ApiModelProperty(notes = "구매후기 블라인드 요청 번호", required = true)
    private Long blindSeq;

    @ApiModelProperty(notes = "블라인드 요청 승인/반려. y or n", required = true)
    private String blindRequestApprovalYn;

    @ApiModelProperty(notes = "블라인드 요청 승인/반려 사유", required = true)
    private String blindRequestApprovalReason;

    @ApiModelProperty(notes = "전시상태 변경 코드. 0 or null = 변경 없음, 1 = 노출, 2 = 블라인드, 3 = 노출중지", required = true)
    private Integer viewStatusCd;

    @ApiModelProperty(notes = "전시상태 변경 사유", required = true)
    private String viewStatusReason;

    @ApiModelProperty(notes = "수정한 admin 사번", required = true)
    private String empNo;

    @ApiModelProperty(notes = "수정한 admin 이름", required = true)
    private String empNm;

    @ApiModelProperty(notes = "수정한 admin email", required = true)
    private String empEmail;

}
