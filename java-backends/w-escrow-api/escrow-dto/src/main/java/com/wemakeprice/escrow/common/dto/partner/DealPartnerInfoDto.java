package com.wemakeprice.escrow.common.dto.partner;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DealPartnerInfoDto {
    @ApiModelProperty(value = "파트너ID", required = true)
    private String partnerId;
    @ApiModelProperty(value = "상호")
    private String partnerNm;
    @ApiModelProperty(value = "대표자명")
    private String partnerOwner;
    @ApiModelProperty(value = "사업자번호")
    private String partnerNo;
    @ApiModelProperty(value = "전화번호(고객문의연락처)")
    private String infoCenter;
    @ApiModelProperty(value = "판매자명(업체명)")
    private String businessNm;
    @ApiModelProperty(value = "대표자이메일")
    private String partnerOwnerEmail;
    @ApiModelProperty(value = "파트너몰사용유무")
    private String mallUseYn;
    @ApiModelProperty(value = "파트너몰명")
    private String mallNm;
    @ApiModelProperty(value = "오픈마켓 약관 동의 여부(Y:동의,N:동의안함,B:미입력)")
    private String openMarketAgreeYn;   //FIXME enum
    @ApiModelProperty(value = "우편번호")
    private String zipcode;
    @ApiModelProperty(value = "지번주소")
    private String addr;
    @ApiModelProperty(value = "도로명주소")
    private String roadAddr;
}