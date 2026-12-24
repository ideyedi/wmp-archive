package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartCouponPath;
import com.wemakeprice.escrow.common.dto.cart.CartPath;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Created by we on 2017- 2- 14.
 */
@EscrowMasterConnection
public interface CartPathSelectMapper {

    /**
     * 고객의 주문상품을 조회한다.
     */
    List<Cart> selectCartPathList(@Param("mid")long mid, @Param("sessionId")String sessionId, @Param("cartPathNo")long cartPathNo, @Param("cartNo")long cartNo);

    /**
     * 주문대상 쿠폰정보 조회
     *
     * @param cartPathNo
     * @param mid
     * @return
     */
    List<CartCouponPath> selectCartCouponList(@Param("cartPathNo") long cartPathNo, @Param("mid") long mid);

    List<CartPath> selectCartPath(@Param("cartPathNo") long cartPathNo);

    Long selectMidByCartPathNo(@Param("cartPathNo") long cartPathNo);
}
