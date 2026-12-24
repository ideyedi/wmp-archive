package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.CartPathSeed;
import com.wemakeprice.escrow.common.dto.cart.CartSave;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * Created by we on 2017- 2- 14.
 */
@EscrowMasterConnection
public interface CartMapper {

    /**
     * 고객의 장바구니를 신규로 생성한다.
     *
     * @param cart the cart
     * @return int int
     */
    long createCartSeed(Cart cart);

    /**
     * 선택한 상품을 장바구니에 저장한다
     * option단위로 저장.
     *
     * @param cartSave the cart
     * @return the int
     */
    int saveCartProd(CartSave cartSave);

    /**
     * 장바구니 상품 정보를 수정한다
     *
     * @param cartSave the cart
     * @return the int
     */
    int updateCartProd(@Param("cartSave") CartSave cartSave, @Param("cartOptionSave") CartOptionSave cartOptionSave);

    /**
     * 장바구니 저장시 중복되는 상품/옵션에 대하여 삭제 처리한다.
     * @param cartNo
     * @return
     */
    int deleteCartProdOption(@Param("cartNo") long cartNo, @Param("prodNo") long prodNo, @Param("mid") long mid);

    int deleteMartCartProdOption(@Param("cartNo") long cartNo, @Param("prodNo") long prodNo, @Param("mid") long mid,
                                 @Param("branchId") String branchId, @Param("cartType") String cartType);

    /**
     * 선택한 장바구니 상품 정보를 삭제한다
     *
     * @param cart the cart
     * @return the int
     */
    int deleteCartSeq(Cart cart);

    /**
     * 선택한 장바구니 상품 정보를 삭제한다
     *
     * @param cart the cart
     * @return the int
     */
    int deleteMultiCartSeq(@Param("cartNo") long cartNo, @Param("deleteOptionList") List<Cart> cart);

    /**
     * 선택한 장바구니 상품 리스트를 삭제한다
     * @param mid
     * @param cartNo
     * @param cartSeqList
     * @return
     */
    int deleteCartList(@Param("mid") long mid, @Param("cartNo") long cartNo, @Param("deleteCartSeqList") List<Long> cartSeqList);

    /**
     * 상품상세 장바구니 저장
     * @param cartSave
     * @param cartOptionSave
     * @return
     */
    int insertCartProdDetail(@Param("cartSave") CartSave cartSave, @Param("cartOptionSave") CartOptionSave cartOptionSave, @Param("cartSeq") long cartSeq);

    /**
     * 장바구니 제한 상품에 대하여 삭제 처리를 한다.
     * @param cartNo
     * @return
     */
    int deleteCartLimitProd(@Param("cartNo") long cartNo, @Param("prodNo") long prodNo);

    /**
     * 장바구니 재고수량 예외 처리수 장바구니 상품 수량 정보를 수정한다.
     *
     * @return the int
     */
    int updateCartStockCount(@Param("cartNo") long cartNo, @Param("cartOptionSave") CartOptionSave cartOptionSave, @Param("stockCount") long stockCount);

    int deleteCartProdLimitList(Map deleteProdMap);

    /**
     * 구매하기 이동시 대상상품을 Y로 변경
     * @param cartSave
     * @param cartOptionSave
     * @return
     */
    int updatePurchaseProd(@Param("cartSave") CartSave cartSave, @Param("cartOptionSave") CartOptionSave cartOptionSave);

    int deleteOrderCreateCartSeq(CartPathSeed cartPathSeed);

    int updateCartPathSeq(@Param("cartSave") CartSave cartSave, @Param("cartOptionSave") CartOptionSave cartOptionSave);

    int updateNoMemberCartProd(@Param("cartSave") CartSave cartSave, @Param("cartOptionSave") CartOptionSave cartOptionSave);

    /**
     * 비회원 회원 장바구니 merge 시 사용 비회원 장바구니 통로 정보를 회원 정보로 업데이트 함
     * @param cartPathSeed
     * @return
     */
    int updateCartPathSeed(@Param("cartPathSeed") CartPathSeed cartPathSeed);

    /**
     * 비회원 회원 장바구니 merge 시 사용 비회원 장바구니 통로 정보를 회원 정보로 업데이트 함
     * @param cartNo
     * @param cartPathNo
     * @return
     */
    int updateCartPath(@Param("cartNo") long cartNo,  @Param("cartPathNo") long cartPathNo);
}
