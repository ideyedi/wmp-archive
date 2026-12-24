package com.wemakeprice.order.cart.validator;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.order.product.CultureProductFinder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static com.wemakeprice.order.builder.cart.CartAggregateBuilder.aCartAggregate;
import static com.wemakeprice.order.builder.cart.DealCartSaveBuilder.anRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class CultureProductValidatorTest {
    @InjectMocks
    private CultureProductValidator validator;

    @Mock
    private CultureProductFinder cultureProductFinder;

    @Test
    public void testCanApply_장바구니담기() {
        CartAggregate aggregate = aCartAggregate()
                .build();

        assertThat(validator.canApply(aggregate)).isFalse();
    }

    @Test
    public void testCanApply_바로구매() {
        CartAggregate aggregate = aCartAggregate()
                .withRequest(anRequest().directOrder()).build();

        assertThat(validator.canApply(aggregate)).isTrue();
    }

    @Test
    public void testValidate_문화상품없음() {
        CartAggregate aggregate = aCartAggregate().build();

        given(cultureProductFinder.hasCultureWithNormalProducts(aggregate.getProducts())).willReturn(false);

        validator.validate(aggregate);
    }

    @Test(expected = CartValidationException.class)
    public void testValidate_문화상품_일반상품동시구매() {
        CartAggregate aggregate = aCartAggregate().build();

        given(cultureProductFinder.hasCultureWithNormalProducts(aggregate.getProducts())).willReturn(true);
        validator.validate(aggregate);
    }
}