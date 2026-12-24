package com.wemakeprice.escrow.common.dto.realtime.wmp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ApiModel("실시간 재고체크 옵션정보(prod/option과 틀림)")
@ToString
@Getter
@NoArgsConstructor
public class WmpPartnerStockOptionInfo {

    @ApiModelProperty(value = "실시간 재고체크 옵션1 타이틀", position = 1)
    private String selectOptionTitle1;

    @ApiModelProperty(value = "실시간 재고체크 옵션1 설정값", position = 2)
    private String optionValue1;

    @ApiModelProperty(value = "실시간 재고체크 옵션2 타이틀", position = 3)
    private String selectOptionTitle2;

    @ApiModelProperty(value = "실시간 재고체크 옵션2 설정값", position = 4)
    private String optionValue2;

    @ApiModelProperty(value = "실시간 재고체크 옵션3 타이틀", position = 3)
    private String selectOptionTitle3;

    @ApiModelProperty(value = "실시간 재고체크 옵션3 설정값", position = 4)
    private String optionValue3;

    @ApiModelProperty(value = "실시간 재고체크 옵션4 타이틀", position = 3)
    private String selectOptionTitle4;

    @ApiModelProperty(value = "실시간 재고체크 옵션4 설정값", position = 4)
    private String optionValue4;

    @ApiModelProperty(value = "실시간 재고체크 옵션5 타이틀", position = 3)
    private String selectOptionTitle5;

    @ApiModelProperty(value = "실시간 재고체크 옵션5 설정값", position = 4)
    private String optionValue5;

    @ApiModelProperty(value = "실시간 재고체크 구매수량", required = true, position = 5)
    private Integer buyQty;

    @ApiModelProperty(value = "실시간 재고체크 업체옵션코드", position = 6)
    private String sellerOptionCode;

    @Builder
    private WmpPartnerStockOptionInfo(String selectOptionTitle1, String optionValue1, String selectOptionTitle2, String optionValue2
            , String selectOptionTitle3, String optionValue3, String selectOptionTitle4, String optionValue4
            , String selectOptionTitle5, String optionValue5, Integer buyQty, String sellerOptionCode) {

        this.selectOptionTitle1 = selectOptionTitle1;
        this.optionValue1 = optionValue1;
        this.selectOptionTitle2 = selectOptionTitle2;
        this.optionValue2 = optionValue2;
        this.selectOptionTitle3 = selectOptionTitle3;
        this.optionValue3 = optionValue3;
        this.selectOptionTitle4 = selectOptionTitle4;
        this.optionValue4 = optionValue4;
        this.selectOptionTitle5 = selectOptionTitle5;
        this.optionValue5 = optionValue5;
        this.buyQty = buyQty;
        this.sellerOptionCode = sellerOptionCode;
    }
}
