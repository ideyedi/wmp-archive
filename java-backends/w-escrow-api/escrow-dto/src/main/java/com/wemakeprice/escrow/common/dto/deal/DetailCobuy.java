package com.wemakeprice.escrow.common.dto.deal;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Setter
@Getter
public class DetailCobuy {

    private String salePriceDispYn; // 가격표시 여부 (Y: 가격노출, N: 가격노출(히든))
}
