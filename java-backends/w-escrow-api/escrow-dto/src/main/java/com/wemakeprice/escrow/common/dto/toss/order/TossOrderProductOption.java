package com.wemakeprice.escrow.common.dto.toss.order;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class TossOrderProductOption {

    @NotNull(message = "선택한 옵션 ID 는 필수입니다.")
    @Size(min = 1, message = "선택한 옵션 ID 는 필수입니다.")
    @Pattern(regexp = "^\\d+-\\d+$", message = "선택한 옵션 ID 포맷이 일치하지 않습니다.")
    @Schema(description = "선택한 옵션 ID", required = true)
    private String optionId; // 포맷 optNo-cartSeq

    @Min(value = 1, message = "수량은 1개 이상이어야 합니다.")
    @Schema(description = "수량", required = true)
    private int quantity;

    @JsonIgnore
    public long getOptNo() {
        String[] optionIds = this.optionId.split("-");
        return Long.parseLong(optionIds[0]);
    }

    @JsonIgnore
    public long getCartSeq() {
        String[] optionIds = this.optionId.split("-");
        return Long.parseLong(optionIds[1]);
    }
}
