package com.wemakeprice.escrow.common.dto.ship;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryAvailableDateResponse {

    @ApiModelProperty(notes = "배송가능일 (배송가능일(시작일)로 부터 30일범위 범위 내 물류휴무일은 제외)", required = true)
    private List<String> deliveryDate;

}


