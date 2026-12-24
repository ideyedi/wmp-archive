package com.wemakeprice.escrow.common.dto.order.complete;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.escrow.common.dto.ship.ShipDoorAccess;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Optional;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@EqualsAndHashCode(callSuper=false)
@ApiModel("주문완료-배송정보")
public class OrderCompleteShipInfo extends BaseModel implements Serializable{

    @JsonProperty(required = true)
    @ApiModelProperty(value = "받는사람이름", required = true, position = 1)
    private String receiverNm;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "연락처", required = true, position = 2)
    private String phone;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "기본주소", required = true, position = 3)
    private String addr1;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "상세주소", required = true, position = 4)
    private String addr2;
    private String zipcode;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "도로명기본주소", required = true, position = 5)
    private String roadAddr1;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "도로명상세주소", required = true, position = 6)
    private String roadAddr2;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "배송시 요청사항", position = 7)
    private String message;
    @ApiModelProperty(value = "새벽배송 출입방법코드", position = 8)
    private ShipDoorAccess doorAccess;
    @ApiModelProperty(value = "새벽배송 출입방법추가정보", position = 9)
    private String doorAccessExtra;
    @ApiModelProperty(value = "새벽배송 출입방법설명", position = 8)
    public String getDoorAccessDisplayText(){
        return Optional.ofNullable(doorAccess)
                .map(ShipDoorAccess::getDisplayText)
                .orElse(null);
    }
}
