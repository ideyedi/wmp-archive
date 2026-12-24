package com.wemakeprice.order.cart.validator;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.service.mart.MartProdValidationService;
import com.wemakeprice.order.product.Products;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50055;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50057;
import static com.wemakeprice.order.builder.cart.CartAggregateBuilder.aCartAggregate;
import static com.wemakeprice.order.builder.product.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;

@RunWith(MockitoJUnitRunner.class)
public class MartRealStockValidatorTest {
    @InjectMocks
    MartRealStockValidator validator;

    @Mock
    MartProdValidationService martProdValidationService;

    @Test
    public void validate_장바구니예외발생시() {
        CartAggregate aggregate = aCartAggregate().withProducts(aProduct()).build();

        Products products = Products.create(aggregate.getProducts());

        doThrow(new CartValidationException(PROD_VALIDATION_50055, PROD_VALIDATION_50055.getMessage()))
                .when(martProdValidationService).invalidStock(products, aggregate.getRequest().getProdCartSave(), aggregate.getRequest().getBranchId());

        assertThatThrownBy(() -> validator.validate(aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(PROD_VALIDATION_50057.getMessage());
    }
}
