package com.wemakeprice.escrow.api.mapper.order;


import com.wemakeprice.escrow.api.config.db.annotation.EscrowSlaveConnection;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartCount;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.green.web.client.header.CartHeader;
import java.util.Set;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@EscrowSlaveConnection
public interface CartSlaveMapper {

    /**
     * 장바구니 저장 상품 갯수 조회
     * 100개 이상일경우 초과된 상품을 삭제 한다.
     */
    int selectSlaveCartProdLimitCount(@Param("cartNo") long cartNo, @Param("cartType") Cart.CartType cartType);

    /**
     * 100개 초과한 삭제대상 상품번호 조회
     */
    List<String> selectSlaveCartProdLimitList(@Param("cartNo") long cartNo, @Param("targetCount") long targetCount, @Param("cartType") Cart.CartType cartType);

    /**
     * 회원/비회원 장바구니 번호 조회
     */
    Long selectMemberCartNo(@Param("mid") long mid, @Param("sessionId") String sessionId);

    /**
     * 회원 / 비회원에 대한 장바구니번호,sessionId,장바구니 수량을 조회한다.
     */
    CartHeader selectCartCookieInfo(@Param("cartNo") long cartNo, @Param("mid") long mid, @Param("sessionId") String sessionId);

    /**
     * 장바구니 수량 조회
     */
    CartCount selectCartCount(@Param("mid") long mid, @Param("sessionId") String sessionId);

    /**
     * 회원 / 비회원에 대한 장바구니 상품 수량을 조회한다.
     */
    Integer selectCartProdCount(@Param("cartNo") long cartNo, @Param("mid") long mid, @Param("sessionId") String sessionId);

    /**
     * M아이디로 장바구니 번호를 조회
     */
    Cart selectCartSeed(@Param("mid") long mid, @Param("sessionId") String sessionId, @Param("cartNo") long cartNo);

    /**
     * 주문번호로 주문했던 상품번호 조회
     */
    Long selectProdNoByOrderNo(@Param("mid") long mid, @Param("orderNo") long orderNo);

    /**
     * 주문번호로 주문했던 옵션정보 조회
     */
    List<OrderOpt> selectOrderOptByOrderNo(long orderNo);

    /**
     * 주문번호로 주문했던 지점ID 조회
     */
    String selectBranchIdByOrderNo(long orderNo);

    List<Cart> selectCartListFromCartSeq(@Param("mid") long mid, @Param("cartSeq") List<Long> cartSeq);

    /**
     * 주문번호로 주문했던 주문상품 조회
     */
    OrderProd selectOrderProdByOrderNo(@Param("orderNo") long orderNo);

    /**
     * 주문번호, 옵션번호로 주문했던 옵션정보 조회
     */
    List<OrderOpt> selectOrderOptByOrderNoAndOptNos(@Param("orderNo") long orderNo, @Param("optNos") Set<Long> optNos);

    /**
     * 구매번호로 주문했던 주문번호 조회
     */
    List<Long> selectOrderNosByPurchaseNo(@Param("purchaseNo") long purchaseNo);
}
