package com.wemakeprice.api.order.helper.cart;

import com.wemakeprice.green.web.client.header.CartHeader;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Delegate;

@Getter
@Setter
@AllArgsConstructor
public class TestCartResponse {
    @Delegate
    private CartHeader cartHeader;

    private long cartPathNo;

    private long mid;
}
