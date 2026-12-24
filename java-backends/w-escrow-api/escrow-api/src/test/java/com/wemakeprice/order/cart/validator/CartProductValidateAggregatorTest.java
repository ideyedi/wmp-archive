package com.wemakeprice.order.cart.validator;

import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.order.builder.cart.CartAggregateBuilder;
import com.wemakeprice.order.cart.validator.product.CartProductValidator;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import static com.wemakeprice.order.builder.cart.CartAggregateBuilder.aCartAggregate;
import static com.wemakeprice.order.builder.product.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class CartProductValidateAggregatorTest {

    @InjectMocks
    private CartProductValidateAggregator cartProductValidateAggregator;

    private CartAggregate aggregate = CartAggregateBuilder.aCartAggregate().build();

    @Test
    public void testCanApply() {
        assertThat(cartProductValidateAggregator.canApply(aggregate)).isTrue();
    }

    @Test
    public void testValidate() {
        CartProductValidator validator = mock(CartProductValidator.class);
        ReflectionTestUtils.setField(cartProductValidateAggregator, "cartProdValidators", Lists.newArrayList(validator));

        Prod product1 = aProduct().withProductNo(1L).build();
        Prod product2 = aProduct().withProductNo(2L).build();

        CartAggregate aggregate = aCartAggregate().withProducts(product1, product2).build();

        given(validator.canApply(product1, aggregate)).willReturn(true);
        given(validator.canApply(product2, aggregate)).willReturn(false);

        cartProductValidateAggregator.validate(aggregate);

        verify(validator).validate(product1, aggregate);
        verify(validator, never()).validate(product2, aggregate);
    }

}
