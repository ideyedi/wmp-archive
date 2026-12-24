package com.wemakeprice.escrow.api.service.slave.cart;

import static com.wemakeprice.order.LogMarker.CART;

import com.wemakeprice.escrow.api.mapper.order.CartSelectMapper;
import com.wemakeprice.escrow.api.mapper.order.CartSlaveMapper;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartCount;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.web.client.header.CartHeader;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

@Slf4j
@RequiredArgsConstructor
@Service
public class CartSlaveService {

    private final CartSlaveMapper cartSlaveMapper;
    private final CartSelectMapper cartSelectMapper;

    /**
     * 장바구니 저장 상품 갯수 조회 (Slave)
     */
    public int selectSlaveCartProdLimitCount(long cartNo, Cart.CartType cartType) {
        int cartProdLimitCount;
        try {
            cartProdLimitCount = cartSlaveMapper.selectSlaveCartProdLimitCount(cartNo, cartType);
        } catch (Exception e) {
            log.info(CART, "[CartSlaveService] selectSlaveCartProdLimitCount slave error");
            cartProdLimitCount = cartSelectMapper.selectCartProdLimitCount(cartNo, cartType);
        }
        return cartProdLimitCount;
    }

    /**
     * 100개 초과한 삭제대상 상품번호 조회
     */
    public List<String> selectSlaveCartProdLimitList(long cartNo, long targetCount, Cart.CartType cartType) {
        List<String> cartProdLimitList;
        try {
            cartProdLimitList = cartSlaveMapper.selectSlaveCartProdLimitList(cartNo, targetCount, cartType);
        } catch (Exception e) {
            log.info(CART, "[CartSlaveService] selectCartProdLimitList slave error");
            cartProdLimitList = cartSelectMapper.selectCartProdLimitList(cartNo, targetCount, cartType);
        }
        return cartProdLimitList;
    }

    /**
     * 장바구니 번호 조회
     */
    public Long getCartNo(long mid, String sessionId) {
        Long cartNo;
        try {
            cartNo = cartSlaveMapper.selectMemberCartNo(mid, sessionId);
            if (cartNo == null || cartNo <= 0) {
                cartNo = cartSelectMapper.selectMemberCartNo(mid, sessionId);
            }
        } catch (Exception e) {
            log.info(CART, "[CartSlaveService] selectMemberCartNo isNotEmpty");
            cartNo = cartSelectMapper.selectMemberCartNo(mid, sessionId);
        }
        return cartNo;
    }

    /**
     * 장바구니쿠키 정보조회
     */
    public CartHeader getCartCookieInfo(long cartNo, long mid, String sessionId) {
        CartHeader cartHeader;
        try {
            cartHeader = cartSlaveMapper.selectCartCookieInfo(cartNo, mid, sessionId);

            if (EscrowStringUtils.isEmpty(cartHeader) || StringUtils.isBlank(cartHeader.getSessionId())) {
                cartHeader = cartSelectMapper.selectCartCookieInfo(cartNo, mid, sessionId);
            }
        } catch (Exception e) {
            log.info(CART, "[CartSlaveService] selectCartCookieInfo slave error");
            cartHeader = cartSelectMapper.selectCartCookieInfo(cartNo, mid, sessionId);
        }
        return cartHeader;
    }

    /**
     * 장바구니 수량 조회
     */
    public CartCount getCartCount(long mid, String sessionId) {
        CartCount cartCount = cartSlaveMapper.selectCartCount(mid, sessionId);
        if (ObjectUtils.isEmpty(cartCount)) {
            cartCount = cartSelectMapper.selectCartCount(mid, sessionId);
        }

        return cartCount;
    }

    /**
     * 회원 / 비회원에 대한 장바구니 상품 수량을 조회
     */
    public Integer getCartProdCount(long cartNo, long mid, String sessionId) {
        Integer cartProdCount;
        try {
            cartProdCount = cartSlaveMapper.selectCartProdCount(cartNo, mid, sessionId);
            if (EscrowStringUtils.isEmpty(cartProdCount)) {
                cartProdCount = cartSelectMapper.selectCartProdCount(cartNo, mid, sessionId);
            }
        } catch (Exception e) {
            log.info(CART, "[CartSlaveService] selectCartProdCount slave error");
            cartProdCount = cartSelectMapper.selectCartProdCount(cartNo, mid, sessionId);
        }
        return cartProdCount;
    }

    /**
     * mid 로 장바구니 번호를 조회
     */
    public Cart getCartSeedInfo(long mid, String sessionId, long cartNo) {
        Cart cartInfo;
        try {
            cartInfo = cartSlaveMapper.selectCartSeed(mid, sessionId, cartNo);
            if (EscrowStringUtils.isEmpty(cartInfo)) {
                cartInfo = cartSelectMapper.selectCartSeed(mid, sessionId, cartNo);
            }
        } catch (Exception e) {
            log.info(CART, "[CartSlaveService] getCartSeed slave error");
            cartInfo = cartSelectMapper.selectCartSeed(mid, sessionId, cartNo);
        }
        return cartInfo;
    }

    /**
     * 주문번호로 주문했던 상품번호 조회
     */
    public Long getProdNoByOrderNo(long mid, long orderNo) {
        return cartSlaveMapper.selectProdNoByOrderNo(mid, orderNo);
    }

    /**
     * 주문번호로 주문했던 옵션정보 조회
     */
    public List<OrderOpt> getOrderOptByOrderNo(long orderNo) {
        try {
            return cartSlaveMapper.selectOrderOptByOrderNo(orderNo);
        } catch (Exception e) {
            log.error("주문번호로 주문했던 옵션정보 조회 오류", e);
            return Collections.emptyList();
        }
    }

    /**
     * 주문번호, 옵션번호로 주문했던 옵션정보 조회
     */
    public List<OrderOpt> getOrderOptByOrderNoAndOptNos(long orderNo, Set<Long> optNos) {
        try {
            return cartSlaveMapper.selectOrderOptByOrderNoAndOptNos(orderNo, optNos);
        } catch (Exception e) {
            log.error("주문번호, 옵션번호로 주문했던 옵션정보 조회 오류", e);
            return Collections.emptyList();
        }
    }

    /**
     * 주문번호로 주문했던 주문상품 조회
     */
    public OrderProd getOrderProdByOrderNo(long orderNo) {
        try {
            return cartSlaveMapper.selectOrderProdByOrderNo(orderNo);
        } catch (Exception e) {
            log.error("주문번호로 주문했던 주문상품 조회 오류", e);
            return null;
        }
    }

    /**
     * 구매번호로 주문했던 주문번호 조회
     */
    public List<Long> getOrderNosByPurchaseNo(long purchaseNo) {
        try {
            return cartSlaveMapper.selectOrderNosByPurchaseNo(purchaseNo);
        } catch (Exception e) {
            log.error("구매번호로 주문했던 주문번호 조회 오류", e);
            return Collections.emptyList();
        }
    }
}
