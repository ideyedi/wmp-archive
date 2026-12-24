package com.wemakeprice.order.cart.validator.product;

import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.order.builder.product.ProductBuilder;
import com.wemakeprice.order.cart.validator.CartAggregate;
import com.wemakeprice.order.cart.validator.product.option.OptionUseValidator;
import com.wemakeprice.order.cart.validator.product.option.TextOptionValidator;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static com.wemakeprice.order.builder.cart.CartAggregateBuilder.aCartAggregate;
import static com.wemakeprice.order.builder.cart.CartOptionSaveBuilder.aCartOption;
import static com.wemakeprice.order.builder.cart.DealCartSaveBuilder.anRequest;
import static com.wemakeprice.order.builder.cart.ProdCartSaveBuilder.anItem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ProductOptionValidatorTest {
    @InjectMocks
    private ProductOptionValidator validator;

    @Mock
    private OptionUseValidator optionUseValidator;

    @Mock
    private TextOptionValidator textOptionValidator;

    @Test
    public void testCanApply_always_true() {
        assertThat(validator.canApply(null, null)).isTrue();
    }

    @Test
    public void testValidate() {
        Prod product = ProductBuilder.aProduct().build();

        CartOptionSave option1 = aCartOption().optNo(1).build();
        CartOptionSave option2 = aCartOption().optNo(2).build();

        CartAggregate aggregate = aCartAggregate()
                .withRequest(anRequest().withItem(
                        anItem().withProductNo(product.getProdNo())
                        .withOption(option1, option2)
                )).build();

        validator.validate(product, aggregate);

        verify(optionUseValidator).validate(product, aggregate, option1);
        verify(optionUseValidator).validate(product, aggregate, option2);
        verify(textOptionValidator).validate(product, option1);
        verify(textOptionValidator).validate(product, option2);
    }
}