package com.wemakeprice.order.api.v1.ordersheet.user;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.service.cart.CartValidationService;
import com.wemakeprice.escrow.common.dto.user.BlackUserInfo;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.order.user.UserClassifyType;
import com.wemakeprice.order.user.UserPurchaseRestrictValidator;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_50304;
import static com.wemakeprice.order.builder.UserBuilder.anUser;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class OrderSheetUserCartValidatorTest {

    @Mock
    private CartValidationService cartValidationService;
    @Mock
    private UserPurchaseRestrictValidator userPurchaseRestrictValidator;
    @InjectMocks
    private OrderSheetUserCartValidator orderSheetUserCartValidator;

    @Rule
    public ExpectedException expectedException = ExpectedException.none();

    @Test
    public void 정상일경우() {
        // given
        long mid = 1L;
        int userStatus = 1;
        String sessionId = "e9380943d584489b8b96b4c5c6e255ad";
        long cartNo = 2L;

        User user = anUser()
                .mid(mid)
                .userStatus(userStatus)
                .userClassify(UserClassifyType.NORMAL)
                .birthday("19840623")
                .blackUserInfos(new BlackUserInfo())
                .build();

        // when
        orderSheetUserCartValidator.validate("e9380943d584489b8b96b4c5c6e255ad", 2L, user);

        // then
        verify(cartValidationService).selectCartValidation(mid, sessionId, cartNo, userStatus);
        verify(userPurchaseRestrictValidator).validate(mid, user.getBlackUserInfo());
    }

    @Test
    public void 개인회원이고_14세미만일경우_예외() {
        // given
        long mid = 1L;
        int userStatus = 1;
        String birthDay = "20200623";
        String sessionId = "e9380943d584489b8b96b4c5c6e255ad";
        long cartNo = 2L;

        User user = anUser()
                .mid(mid)
                .userStatus(userStatus)
                .userClassify(UserClassifyType.NORMAL)
                .birthday(birthDay)
                .build();

        // except
        expectedException.expect(CartValidationException.class);
        expectedException.expectMessage(CART_COMMON_VALIDATION_50304.getMessage());

        // when
        orderSheetUserCartValidator.validate(sessionId, cartNo, user);

        // then
        verify(cartValidationService, never()).selectCartValidation(mid, sessionId, cartNo, userStatus);
        verify(userPurchaseRestrictValidator, never()).validate(any(), any());
    }
}