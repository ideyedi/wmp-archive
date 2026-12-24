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
@Api(description = "상품Q&A주문정보")
public class ProdQuestionOrderInfo extends BaseModel {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "결제번호", required = true, position = 1)
    private long paymentNo;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문번호", required = true, position = 2)
    private long orderNo;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품번호", required = true, position = 3)
    private long prodNo;


}
