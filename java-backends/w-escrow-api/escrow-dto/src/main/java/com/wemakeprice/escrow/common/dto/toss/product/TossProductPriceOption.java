package com.wemakeprice.escrow.common.dto.toss.product;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class TossProductPriceOption {

    @Schema(description = "선택한 옵션 ID", required = true)
    private String optionId; // 포맷 optNo-cartSeq
}
