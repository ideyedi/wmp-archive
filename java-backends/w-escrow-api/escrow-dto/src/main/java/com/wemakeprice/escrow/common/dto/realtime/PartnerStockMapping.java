package com.wemakeprice.escrow.common.dto.realtime;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.util.StringUtils;

@ApiModel("실시간 재고체크")
@ToString
@Getter
@Setter
public class PartnerStockMapping {

    @ApiModelProperty(value = "파트너 ID", position = 1)
    private String partnerId;

    @ApiModelProperty(value = "파트너명", position = 2)
    private String partnerNm;

    @ApiModelProperty(value = "매핑 URL", position = 3)
    private String partnerMappingUrl;

    @ApiModelProperty(value = "선차감 URL", position = 4)
    private String fixedStockMappingUrl;

    @ApiModelProperty(value = "가격체크 URL", position = 5)
    private String priceMappingUrl;

    @ApiModelProperty(value = "사용여부", position = 6)
    private String useYn;

    @ApiModelProperty(value = "사용여부 텍스트", position = 7)
    private String useYnTxt;

    @ApiModelProperty(value = "선차감 사용여부", position = 8)
    private String fixedStockUseYn;

    @ApiModelProperty(value = "선차감 사용여부", position = 9)
    private String fixedStockUseYnTxt;

    @ApiModelProperty(value = "가격체크 사용여부", position = 10)
    private String priceUseYn;

    @ApiModelProperty(value = "가격체크 사용여부", position = 11)
    private String priceUseYnTxt;

    @ApiModelProperty(notes = "등록자아이디", position = 12)
    private String regId;

    @ApiModelProperty(notes = "등록자명", position = 13)
    private String regNm;

    @ApiModelProperty(notes = "등록일시", position = 14)
    private String regDt;

    @ApiModelProperty(notes = "수정자아이디", position = 15)
    private String chgId;

    @ApiModelProperty(notes = "수정자명", position = 13)
    private String chgNm;

    @ApiModelProperty(notes = "수정일시", position = 14)
    private String chgDt;

    public boolean isRealTimeStockCheckAvailable() {
        return StringUtils.hasText(this.partnerMappingUrl) && "Y".equals(this.useYn);
    }

    public boolean isRealTimePriceCheckAvailable() {
        return StringUtils.hasText(this.priceMappingUrl) && "Y".equals(this.priceUseYn);
    }
}
