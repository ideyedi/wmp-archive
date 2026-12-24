package com.wemakeprice.order.api.v1.ordersheet.user;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.service.cart.CartValidationService;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.util.OrderUtils;
import com.wemakeprice.order.user.UserPurchaseRestrictValidator;
import com.wemakeprice.order.util.BooleanUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_50304;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderSheetUserCartValidator {

    private final CartValidationService cartValidationService;
    private final UserPurchaseRestrictValidator userPurchaseRestrictValidator;

    /**
     * 주문정보 조회전 Validation
     * <p>
     * 1. 개인회원 14미만 회원 주문제한
     * 2. 주문서 조회 Validation
     * 3. 블랙리스트 유저 Validation
     *
     * @throws Exception
     */
    public void validate(String sessionId, long cartNo, User user) {
        long mid = user.getMid();

        boolean isBusinessMember = BooleanUtil.convertFromDBCode(user.getBusinessMember());
        int age = OrderUtils.getAge(user.getBirthDay());

        //개인회원이고 14세 미만일 경우 주문서로 진입전 튕긴다.
        if (mid != 0 && !isBusinessMember && age != 999 && age < 14) {
            throw new CartValidationException(CART_COMMON_VALIDATION_50304, CART_COMMON_VALIDATION_50304.getMessage());
        }
        cartValidationService.selectCartValidation(mid, sessionId, cartNo, user.getUserStatus());
        userPurchaseRestrictValidator.validate(mid, user.getBlackUserInfo());
    }
}