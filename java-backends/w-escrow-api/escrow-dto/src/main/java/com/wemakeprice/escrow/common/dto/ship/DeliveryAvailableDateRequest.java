package com.wemakeprice.escrow.common.dto.ship;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.Min;

@ToString
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryAvailableDateRequest {

    @ApiModelProperty(notes = "희망배송일 사용 구분 ex) LG : L , 삼성 : S , 기타 :E", required = true)
    private String hopeDeliveryType;

    @ApiModelProperty(notes = "외부업체코드 (LG일 경우 : 위메프파트너ID)")
    private String extSellerCd;

    @ApiModelProperty(notes = "외부상품코드 (옵션 없는 상품 : 업체상품코드, 옵션 있는 상품 : 업체옵션코드", required = true)
    private String extProdCd;

    @ApiModelProperty(notes = "위메프파트너ID")
    private String partnerId;

    @ApiModelProperty(notes = "위메프상품코드", required = true)
    private String prodNo;

    @ApiModelProperty(notes = "위메프옵션코드")
    private String optNo;

    @Min(value = 1)
    @ApiModelProperty(notes = "수량", required = true)
    private int qty;

}


