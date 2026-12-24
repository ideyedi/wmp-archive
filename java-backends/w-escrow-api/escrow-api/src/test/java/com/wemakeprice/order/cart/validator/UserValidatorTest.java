package com.wemakeprice.order.cart.validator;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.common.dto.user.BlackUserInfo;
import com.wemakeprice.order.user.BlackUserFilter;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static com.wemakeprice.order.builder.UserBuilder.anUser;
import static com.wemakeprice.order.builder.cart.CartAggregateBuilder.aCartAggregate;
import static com.wemakeprice.order.builder.cart.DealCartSaveBuilder.anRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Matchers.anyList;

@RunWith(MockitoJUnitRunner.class)
public class UserValidatorTest {

    @InjectMocks
    private UserValidator userValidator;

    @Mock
    private BlackUserFilter blackUserFilter;

    @Test
    public void testCanApply_member_buy() {
        CartAggregate aggregate = aCartAggregate().member().withRequest(
                anRequest().directOrder()
        ).build();

        assertThat(userValidator.canApply(aggregate)).isTrue();
    }

    @Test
    public void testCanApply_member_not_buy() {
        CartAggregate aggregate = aCartAggregate().member().build();

        assertThat(userValidator.canApply(aggregate)).isFalse();
    }

    @Test
    public void testCanApply_nonmember() {
        CartAggregate aggregate = aCartAggregate().nonmember().build();

        assertThat(userValidator.canApply(aggregate)).isFalse();
    }

    @Test(expected = CartValidationException.class)
    public void testValidate_blackUser() {
        CartAggregate request = aCartAggregate().withUser(anUser().blackUserInfos(new BlackUserInfo())).build();

        BlackUserInfo blackUserInfo = new BlackUserInfo();
        blackUserInfo.setEndDate("2020-02-29 10:00:00");
        given(blackUserFilter.filterPurchaseRestrict(anyList())).willReturn(blackUserInfo);

        userValidator.validate(request);
    }

    @Test
    public void testValidate_blackUser_no_restriction() {
        CartAggregate request = aCartAggregate().withUser(anUser().blackUserInfos(new BlackUserInfo())).build();

        BlackUserInfo blackUserInfo = new BlackUserInfo();
        given(blackUserFilter.filterPurchaseRestrict(anyList())).willReturn(blackUserInfo);

        userValidator.validate(request);
    }
}
