package com.wemakeprice.escrow.api.service.order.production.validator;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.mapper.order.CartMapper;
import com.wemakeprice.escrow.api.mapper.order.CartPathSelectMapper;
import com.wemakeprice.escrow.api.mapper.order.CartValidationMapper;
import com.wemakeprice.escrow.api.mapper.order.OrderMapper;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.green.web.client.header.CartHeader;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

import static com.wemakeprice.escrow.common.Constants.Y;

@Slf4j
@Component
public class CartPathSeedValidator {
    @Autowired
    @SuppressWarnings("all")
    private CartPathSelectMapper cartPathSelectMapper;
    @Autowired
    @SuppressWarnings("all")
    private CartMapper cartMapper;
    @Autowired
    @SuppressWarnings("all")
    private CartValidationMapper cartValidationMapper;
    @Autowired
    @SuppressWarnings("all")
    private OrderMapper orderMapper;

    /**
     * 주문서 페이지 생성시 사용한 cartPathNo가 유효한지 체크
     * cartPathNo로 조회시 정보가 미존재할경우 Exception 발생함.
     */
    public void validate(OrderRequest orderRequest) {
        long mid = orderRequest.getMid();
        CartHeader cartHeader = orderRequest.getCartHeader();
        String sessionId = cartHeader.getSessionId();
        long cartNo = cartHeader.getCartNo();
        long cartPathNo = orderRequest.getCartPathSeed().getCartPathNo();
        String userStatus = orderRequest.getJoinNonuserParam().getUserStatus();

        Cart cart = new Cart();

        /** 비회원은 cart_path_seed조회시 0값임. **/
        if (userStatus.equals(Y)) {
            cart.setMid(0L);
        } else {
            cart.setMid(mid);
        }
        cart.setSessionId(sessionId);
        cart.setCartNo(cartNo);
        cart.setCartPathNo(cartPathNo);
        List<Cart> rtnCartList = cartPathSelectMapper.selectCartPathList(cart.getMid(), cart.getSessionId(), cart.getCartPathNo(), cart.getCartNo());

        if(CollectionUtils.isEmpty(rtnCartList)) {
            log.info("cart_path_seed에 주문가능 상품 미존재 ... cartNo={}, cartPathNo={}", cartNo, cartPathNo);
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5032, EscrowApiResult.ORDER_CREATE_ERROR_5032.getMessage());
        }

        Date compareDate = DateTimeUtils.addMinutes(DateTimeUtils.getCurrentDate(), Constants.CART_PATH_SEED_INTERVAL_MINUTE);
        boolean isOrderLimit = rtnCartList.stream().anyMatch(p -> p.getCreateDt().getTime() < compareDate.getTime());

        if (isOrderLimit) {
            log.info("cart_path_seed에 주문가능 상품 미존재 ... cartNo={}, cartPathNo={}", cartNo, cartPathNo);
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5110, EscrowApiResult.ORDER_CREATE_ERROR_5110.getMessage());
        }
    }
}
