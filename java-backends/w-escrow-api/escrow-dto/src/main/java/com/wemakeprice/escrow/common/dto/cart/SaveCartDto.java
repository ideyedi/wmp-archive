package com.wemakeprice.escrow.common.dto.cart;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@ApiModel("장바구니 저장")
public class SaveCartDto {
    @JsonProperty(required = true)
    @ApiModelProperty(value = "구매하기여부(Y/N)", required = true)
    private String selectionYn;

    @ApiModelProperty(value = "딜번호")
    private long dealNo;

    @ApiModelProperty(value = "지점정보")
    private String branchId;

    @JsonProperty(required = true)
    @ApiModelProperty(value = "상품정보", required = true)
    private List<ProdCartSave> prodCartSave;
}
