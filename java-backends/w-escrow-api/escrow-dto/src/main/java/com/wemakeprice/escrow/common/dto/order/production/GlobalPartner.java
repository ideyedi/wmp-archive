package com.wemakeprice.escrow.common.dto.order.production;

import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * 개인정보 국외이전 이용약관을 위한
 * 글로벌 파트너
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
public class GlobalPartner {
    @ApiModelProperty(value = "업체명", required = true)
    private String businessNm;
    @ApiModelProperty(value = "국가명", required = true)
    private String countryNm;
    @ApiModelProperty(value = "고객문의연락처", required = true)
    private String infoCenter;
}
