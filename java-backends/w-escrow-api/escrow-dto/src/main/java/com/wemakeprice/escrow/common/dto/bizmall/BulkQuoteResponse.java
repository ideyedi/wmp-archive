package com.wemakeprice.escrow.common.dto.bizmall;

import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.user.User;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class BulkQuoteResponse {
    private User user;
    private List<CartShipPolicyNo> bundles; // 장바구니 배송 정책 목록
}
