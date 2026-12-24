package com.wemakeprice.escrow.api.mapper.order;


import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartCount;
import com.wemakeprice.escrow.common.dto.cart.CartOptionParam;
import com.wemakeprice.green.web.client.header.CartHeader;

import org.apache.ibatis.annotations.Param;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by we on 2017- 2- 14.
 */
@EscrowMasterConnection
public interface CartSelectMapper {


    /**
     * 회원/비회원 장바구니 번호 조회
     */
    Long selectMemberCartNo(@Param("mid") long mid, @Param("sessionId") String sessionId);

    /**
     * M아이디로 장바구니 번호를 조회
     */
    Cart selectCartSeed(@Param("mid") long mid, @Param("sessionId") String sessionId, @Param("cartNo") long cartNo);


    /**
     * 고객의 장바구니를 조회한다
     */
    ArrayList<Cart> selectCartList(Cart cart);

    ArrayList<Cart> selectCartListForAll(Cart cart);

    /**
     * 장바구니 동일 상품정보 존재 유무 조회
     * 조회조건 : cart_no, prod_no, opt_no, topt1_val, topt2_val, mid
     */
    ArrayList<Cart> selectCartProdDetail(@Param("cartNo") long cartNo, @Param("prodNo") long prodNo, @Param("optNo") long optNo,
                                         @Param("topt1Val") String topt1Val, @Param("topt2Val") String topt2Val, @Param("mid") long mid,
                                         @Param("branchId") String branchId,
                                         @Param("cartType") String cartType);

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
     * 장바구니 저장 상품 갯수 조회
     * 100개 이상일경우 초과된 상품을 삭제 한다.
     */
    int selectCartProdLimitCount(@Param("cartNo") long cartNo, @Param("cartType") Cart.CartType cartType);

    /**
     * 100개 초과한 삭제대상 상품번호 조회
     */
    List<String> selectCartProdLimitList(@Param("cartNo") long cartNo, @Param("targetCount") long targetCount, @Param("cartType") Cart.CartType cartType);


    /**
     * 옵션수정 대상 정보를 조회한다.
     */
    ArrayList<Cart> selectOptionList(CartOptionParam optParam);


    /**
     * 비회원 장바구니 통로 MAX 번호 조회
     */
    Long selectCartPathNo(@Param("cartNo") long cartNo, @Param("sessionId") String sessionId);

    /**
     * 비회원 회원 장바구니 Merge 시 사용
     * 장바구니 통로에 담긴 상품 리스트만 조회
     */
    ArrayList<Cart> selectCartListForCartPath(Cart cart);

    /**
     * 장바구니 상품 정보 조회. 장바구니 통로에 저장 위해 사용
     */
    Cart selectCartForCartPath(@Param("cartSeq") long cartSeq);
}
