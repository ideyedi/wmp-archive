package com.wemakeprice.escrow.common.dto.realtime.wmp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@ToString
@Getter
@NoArgsConstructor
public class WmpPartnerProductPriceInfo {

    @ApiModelProperty(notes = "실시간 가격체크 상품번호", required = true)
    private long productNo;

    @ApiModelProperty(notes = "실시간 가격체크 업체상품코드")
    private String sellerProdCode;

    @ApiModelProperty(notes = "상품가격", required = true)
    private long prodPrice;

    @Setter
    @ApiModelProperty(notes = "할인가격")
    private long discountPrice;

    @Setter
    @ApiModelProperty(notes = "할인번호")
    private int discountNo;

    // todo - [OC-1367]
//    @ApiModelProperty(notes = "옵션 정보 (선택형 옵션인 경우)")
//    private List<WmpPartnerPriceOptionInfo> optionInfo;

    @Builder
    private WmpPartnerProductPriceInfo(long productNo, String sellerProdCode, long prodPrice, long discountPrice, int discountNo/*, List<WmpPartnerPriceOptionInfo> optionInfo*/) {
        this.productNo = productNo;
        this.sellerProdCode = sellerProdCode;
        this.prodPrice = prodPrice;
        this.discountPrice = discountPrice;
        this.discountNo = discountNo;
        // todo - [OC-1367]
//        this.optionInfo = CollectionUtils.isEmpty(optionInfo) ? null : optionInfo;
    }
}
