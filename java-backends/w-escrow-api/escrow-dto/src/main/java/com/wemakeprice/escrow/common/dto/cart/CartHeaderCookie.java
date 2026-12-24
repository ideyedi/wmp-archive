package com.wemakeprice.escrow.common.dto.cart;

import com.wemakeprice.escrow.common.dto.BaseModel;
import io.swagger.annotations.Api;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "장바구니")
public class CartHeaderCookie extends BaseModel {

    private Long cartNo;
    private String sessionId;
    private Integer cartQty;
    private Integer martQty;
}
