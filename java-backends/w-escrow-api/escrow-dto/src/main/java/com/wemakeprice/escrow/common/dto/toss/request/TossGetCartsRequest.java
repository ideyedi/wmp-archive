package com.wemakeprice.escrow.common.dto.toss.request;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class TossGetCartsRequest {

    @NotNull(message = "고객 ID 는 필수입니다.")
    @Size(min = 1, message = "고객 ID 는 필수입니다.") // @NotBlank 가 안먹힘
    @Pattern(regexp = "^\\d*$", message = "고객 ID 에 숫자 이외에 문자가 있습니다.")
    @Schema(description = "고객 ID", required = true)
    private String customerId;

    @Schema(description = "마지막으로 본 장바구니 상품 ID")
    private String lastId;

    @Schema(description = "가져올 상품목록의 개수")
    private Integer size;
}
