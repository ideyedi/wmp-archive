package com.wemakeprice.review.api.apimodels;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.OptionInfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OptionDataDto {
    @ApiModelProperty(notes = "주문번호")
    private Long orderNo;

    @ApiModelProperty(notes = "옵션 번호")
    private Long optNo;

    @ApiModelProperty(notes = "옵션 명")
    private String optTitle;

    @ApiModelProperty(notes = "사용자 mid")
    private Long mid;

    @ApiModelProperty(notes = "사용자ID")
    private String userId;

    @ApiModelProperty(notes = "사용자명")
    private String userName;

    @ApiModelProperty(notes = "상품번호")
    private Long prodNo;

    @ApiModelProperty(notes = "상품명")
    private String prodNm;

    @ApiModelProperty(notes = "옵션 합계 금액")
    private Integer totalAmount;

    @ApiModelProperty(notes = "판매자 ID")
    private String partnerId;

    @ApiModelProperty(notes = "판매자명")
    private String businessNm;

    @ApiModelProperty(notes = "결제번호")
    private Long paymentCd;

    @ApiModelProperty(notes = "옵션 정보")
    private OptionInfo orderOpt;

    @ApiModelProperty(notes = "선택 옵션 사용 여부 - Y or N", required = true)
    private String optSelUseYn;

    @ApiModelProperty(notes = "텍스트 옵션 사용 여부 - Y or N", required = true)
    private String optTxtUseYn;
}
