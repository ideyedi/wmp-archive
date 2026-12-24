package com.wemakeprice.escrow.common.dto.prod;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.ibatis.type.Alias;

@Data
@Alias("Order.Partner")
@ApiModel("Order > 파트너몰정보")
public class Partner {
    @ApiModelProperty(value = "업체명", required = true)
    private String businessNm;
    @ApiModelProperty(value = "파트너몰명", required = true)
    private String mallNm;
    @ApiModelProperty(value = "노출 파트너명", required = true)
    private String displayPartnerNm;
    @ApiModelProperty(value = "파트너몰사용 유무(Y : 사용, N : 사용 안함)", required = true)
    private String mallUseYn;
    @ApiModelProperty(value = "파트너몰URL", required = true)
    private String mallUrl;
    @ApiModelProperty(value = "오픈마켓 약관동의여부", required = true)
    private String openMarketAgreeYn;
    @ApiModelProperty(value = "사업자유형(법인:CORP, 개인:SIMP, 글로벌:GLOBAL)", required = true)
    private String operatorType;
    @ApiModelProperty(value = "국가명", required = true)
    private String countryNm;
    @ApiModelProperty(value = "고객문의연락처", required = true)
    private String infoCenter;
}
