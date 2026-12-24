package com.wemakeprice.escrow.common.dto.order;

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
@Api(description = "주문 포인트 비밀번호")
public class OrderPointPassword extends BaseModel {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "mid", required = true)
    private long mid;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "고객비밀번호", required = true)
    private String password;
}
