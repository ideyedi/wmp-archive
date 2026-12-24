package com.wemakeprice.order.cart.validator;

import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class CartValidateAggregatorTest {
    @InjectMocks
    private CartValidateAggregator service;

    @Mock
    private CartAggregator cartAggregator;

    private DealCartSave request = new DealCartSave();

    private CartAggregate aggregate = mock(CartAggregate.class);

    @Test
    public void testValidate() throws Exception {
        CartValidator success = mock(CartValidator.class);
        CartValidator notApplied = mock(CartValidator.class);
        given(success.canApply(aggregate)).willReturn(true);
        given(notApplied.canApply(aggregate)).willReturn(false);

        ReflectionTestUtils.setField(service, "cartValidators", Lists.newArrayList(success, notApplied));

        given(cartAggregator.create(request)).willReturn(aggregate);

        service.validate(request);

        verify(success).validate(aggregate);
        verify(notApplied).canApply(aggregate);
        verify(notApplied, never()).validate(aggregate);
    }

    @Test(expected = RuntimeException.class)
    public void testValidate_throw_exception() throws Exception {
        CartValidator success = mock(CartValidator.class);
        given(success.canApply(aggregate)).willReturn(true);

        CartValidator fail = new CartValidator() {
            @Override
            public boolean canApply(CartAggregate cartAggregate) {
                return true;
            }

            @Override
            public void validate(CartAggregate aggregate) {
                throw new RuntimeException("error");
            }
        };

        ReflectionTestUtils.setField(service, "cartValidators", Lists.newArrayList(success, fail));

        given(cartAggregator.create(request)).willReturn(aggregate);

        service.validate(request);
    }
}
