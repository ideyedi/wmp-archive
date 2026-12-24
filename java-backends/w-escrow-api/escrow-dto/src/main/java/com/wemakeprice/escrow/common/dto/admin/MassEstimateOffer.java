package com.wemakeprice.escrow.common.dto.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@Api(description = "대량견적신청")
public class MassEstimateOffer {

    @ApiModelProperty(value = "신청번호", required = true, position = 1)
    private long offerNo;
    @ApiModelProperty(value = "회원번호", required = true, position = 2)
    private long mid;
    @ApiModelProperty(value = "회원아이디", required = true, position = 3)
    private String userId;
    @ApiModelProperty(value = "상호명", required = true, position = 4)
    private String companyNm;
    @ApiModelProperty(value = "담당자명", required = true, position = 5)
    private String managerNm;
    @ApiModelProperty(value = "담당자연락처", required = true, position = 6)
    private String managerMobile;
    @ApiModelProperty(value = "담당자이메일", required = true, position = 7)
    private String managerEmail;
    @ApiModelProperty(value = "참고사항", position = 8)
    private String offerInfo;
    @ApiModelProperty(notes = "등록일시", position = 9)
    private String regDt;
    @ApiModelProperty(value = "대량견적신청 상품리스트", required = true, position = 10)
    private List<MassEstimateOfferProd> massEstimateOfferProdList;

}