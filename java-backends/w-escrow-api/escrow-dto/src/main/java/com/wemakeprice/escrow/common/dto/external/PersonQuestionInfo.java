package com.wemakeprice.escrow.common.dto.external;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.escrow.common.dto.BaseModel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "1:1문의-주문상품조회")
public class PersonQuestionInfo extends BaseModel {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "회원일련번호", required = true)
    private long mid;
    @ApiModelProperty(notes = "결제번호", required = true)
    long paymentNo;
    @ApiModelProperty(notes = "묶음번호", required = true)
    long bundleNo;
    @ApiModelProperty(notes = "주문번호", required = true)
    long orderNo;
    @ApiModelProperty(notes = "상품번호", required = true)
    long prodNo;
    @ApiModelProperty(notes = "상품명", required = true)
    String prodNm;
    @ApiModelProperty(notes = "MD아이디", required = true)
    String mdEmpNo;
    @ApiModelProperty(notes = "주문일시", required = true)
    String orderDt;
    @ApiModelProperty(notes = "주문상태", required = true)
    private String shipStatus;


}
