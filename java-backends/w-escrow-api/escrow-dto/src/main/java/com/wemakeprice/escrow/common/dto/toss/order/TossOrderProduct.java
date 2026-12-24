package com.wemakeprice.escrow.common.dto.toss.order;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class TossOrderProduct {

    @NotNull(message = "상품 ID 는 필수입니다.")
    @Size(min = 1, message = "상품 ID 는 필수입니다.")
    @Pattern(regexp = "^\\d*$", message = "상품 ID 에 숫자 이외에 문자가 있습니다.")
    @Schema(description = "상품 ID", required = true)
    private String productId;

    @Valid
    @NotNull(message = "선택한 옵션 목록은 필수입니다.")
    @Size(min = 1, message = "선택한 옵션 목록은 1개 이상이어야 합니다.")
    @Schema(description = "선택한 옵션 목록", required = true)
    private List<TossOrderProductOption> selectedOptions;

    @Schema(description = "선택한 상품 쿠폰 ID 목록", required = true)
    private List<String> selectedProductCouponIds; // 값을 받아도 사용하지 않기로 협의함
}
