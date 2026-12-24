package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.CartPath;
import com.wemakeprice.escrow.common.dto.cart.CartPathSeed;
import com.wemakeprice.escrow.common.dto.cart.CartSave;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * Created by we on 2017- 2- 14.
 */
@EscrowMasterConnection
public interface CartPathMapper {

    /**
     * 고객의 장바구니를 신규로 생성한다.
     */
    long createCartPathSeed(CartPathSeed CartPathSeed);

    /**
     * 딜(상품)상세에서 구매하기 클릭시
     * 구매대상 상품정보를 cartPath에 저장한다.
     * @param cartSave
     * @param cartOptionSave
     * @return
     */
    int insertCartPathProd(@Param("cartSave") CartSave cartSave, @Param("cartOptionSave") CartOptionSave cartOptionSave);

    /**
     * 장바구니에서 구매하기 클릭시
     * 구매대상 상품정보를 cartPath에 저장한다
     * @param cart
     * @return
     */
    int insertCartPathCart(Cart cart);

    /**
     * 주문서 쿠폰대상 상품정보 저장
     * @return
     */
    int insertCartCouponPath(Map cartCouponPath);

    /**
     * 주문서 쿠폰대상 상품정보 저장
     * @return
     */
    Integer deleteCartCouponPath(@Param("cartPathNo") long cartPathNo, @Param("mid") long mid, @Param("sessionId") String sessionId);

    int updateCartPathSeedOrderYn(@Param("cartPathNo") long cartPathNo, @Param("comment") String comment);
    int updateCartPathOptPrice(@Param("cartPathNo") long cartPathNo, @Param("cartPaths")List<CartPath> cartPaths);
}
