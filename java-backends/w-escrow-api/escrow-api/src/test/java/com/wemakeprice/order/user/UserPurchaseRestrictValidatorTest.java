package com.wemakeprice.order.user;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.common.dto.user.BlackUserInfo;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;


@RunWith(MockitoJUnitRunner.class)
public class UserPurchaseRestrictValidatorTest {
    @Mock
    private BlackUserFilter blackUserFilter;
    @InjectMocks
    private UserPurchaseRestrictValidator userPurchaseRestrictValidator;

    @Rule
    public ExpectedException expectedException = ExpectedException.none();

    @Test
    public void 비회원일_경우_유효성검사를_하지않는다() {
        //given
        long mid = 0L;
        List<BlackUserInfo> blackUserList = Collections.emptyList();

        //when
        userPurchaseRestrictValidator.validate(mid, blackUserList);

        //then
        verify(blackUserFilter, never()).filterPurchaseRestrict(anyList());
    }

    @Test
    public void BlackUser가_없을_경우_유효성검사를_하지않는다() {
        //given
        long mid = 1L;
        List<BlackUserInfo> blackUserList = Collections.emptyList();

        //when
        userPurchaseRestrictValidator.validate(mid, blackUserList);

        //then
        verify(blackUserFilter, never()).filterPurchaseRestrict(anyList());
    }

    @Test
    public void BlackUser가_정지기간에_속하지_않을_경우_통과() {
        //given
        long mid = 1L;

        final BlackUserInfo blackUserInfo = new BlackUserInfo();
        blackUserInfo.setBlackUserType(2);
        blackUserInfo.setStartDate("1900-06-23 10:00:00");
        blackUserInfo.setEndDate("1900-12-30 23:59:59");

        final List<BlackUserInfo> blackUserList = Collections.singletonList(blackUserInfo);

        UserPurchaseRestrictValidator userPurchaseRestrictValidator = new UserPurchaseRestrictValidator(new BlackUserFilter());

        //when
        userPurchaseRestrictValidator.validate(mid, blackUserList);
    }

    @Test
    public void BlackUser가_정지기간인_경우_예외() {
        //given
        long mid = 1L;

        final BlackUserInfo blackUserInfo = new BlackUserInfo();
        blackUserInfo.setBlackUserType(2);
        blackUserInfo.setStartDate("2020-06-23 10:00:00");
        blackUserInfo.setEndDate("9999-12-30 23:59:59");

        final List<BlackUserInfo> blackUserList = Collections.singletonList(blackUserInfo);

        UserPurchaseRestrictValidator userPurchaseRestrictValidator = new UserPurchaseRestrictValidator(new BlackUserFilter());

        // except
        expectedException.expect(CartValidationException.class);

        // when
        userPurchaseRestrictValidator.validate(mid, blackUserList);
    }
}