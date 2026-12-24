package com.wemakeprice.escrow.common.dto.toss.response;

import com.wemakeprice.escrow.common.dto.toss.cart.TossCartProduct;
import com.wemakeprice.escrow.common.dto.toss.price.TossPriceInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TossGetCartsResponse implements TossResponseData {

    @Schema(description = "장바구니 상품 목록", required = true)
    private List<TossCartProduct> cartProducts;

    @Schema(description = "장바구니 가격정보", required = true)
    private TossPriceInfo priceInfo;

    @Schema(description = "페이징에 사용할 기준 ID (장바구니 상품 중 가장 오래된 ID) 빈 목록의 경우만 null")
    private String lastId;

    public static TossGetCartsResponse create(List<TossCartProduct> cartProducts, TossPriceInfo priceInfo, String lastId) {
        return new TossGetCartsResponse(cartProducts, priceInfo, lastId);
    }
}

