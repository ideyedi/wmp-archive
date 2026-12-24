package com.wemakeprice.escrow.common.dto.toss.request;

import com.wemakeprice.escrow.common.dto.toss.order.TossOrderProduct;
import com.wemakeprice.escrow.common.dto.toss.shipping.TossShipping;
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
public class TossOrderRequest {

    @NotNull(message = "고객 ID 는 필수입니다.")
    @Size(min = 1, message = "고객 ID 는 필수입니다.")
    @Pattern(regexp = "^\\d*$", message = "고객 ID 에 숫자 이외에 문자가 있습니다.")
    @Schema(description = "고객 ID", required = true)
    private String customerId;

    @Valid
    @NotNull(message = "주문상품 목록은 1개 이상이어야 합니다.")
    @Size(min = 1, message = "주문상품 목록은 1개 이상이어야 합니다.")
    @Schema(description = "주문상품 목록", required = true)
    private List<TossOrderProduct> products;

    @Schema(description = "배송지 정보", required = true)
    private TossShipping shipping; // 값을 받아도 사용하지 않기로 협의함

    @Schema(description = "사용할 장바구니 쿠폰 ID 목록", required = true)
    private List<String> selectedCartCouponIds; // 값을 받아도 사용하지 않기로 협의함

    @Schema(description = "개인통관고유부호, 해외배송 상품이 있을 경우 전달")
    private String customsClearanceCode; // 값을 받아도 사용하지 않기로 협의함
}
