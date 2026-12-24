package com.wemakeprice.order.cart.validator.product;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.util.AppPlatformUtils;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.order.cart.validator.CartAggregate;
import com.wemakeprice.order.product.SaleStatus;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockedStatic;
import org.mockito.junit.MockitoJUnitRunner;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50008;
import static com.wemakeprice.order.builder.cart.CartAggregateBuilder.aCartAggregate;
import static com.wemakeprice.order.builder.cart.DealCartSaveBuilder.anRequest;
import static com.wemakeprice.order.builder.product.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mockStatic;

@RunWith(MockitoJUnitRunner.class)
public class ProductStatusValidatorTest {

    private static MockedStatic<AppPlatformUtils> appPlatformUtils;

    @InjectMocks
    private ProductStatusValidator validator;

    @Before
    public void setUp() {
        appPlatformUtils = mockStatic(AppPlatformUtils.class);
    }

    @After
    public void close() {
        appPlatformUtils.close();
    }

    @Test
    public void testCanApply_항상_true() {
        assertThat(validator.canApply(null, null)).isTrue();
    }

    @Test
    public void testValidate_normal() {
        Prod product = aProduct().build();
        CartAggregate aggregate = aCartAggregate().build();

        validator.validate(product, aggregate);
    }

    @Test
    public void testValidate_no_display_deal() {
        Prod product = aProduct().display(false).build();
        CartAggregate aggregate = aCartAggregate().withRequest(anRequest().deal()).build();

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasMessage("판매되지 않는 상품은 장바구니에 담을 수 없으며, 내역에서 삭제됩니다.");
    }

    @Test
    public void testValidate_no_display() {
        Prod product = aProduct().display(false).build();
        CartAggregate aggregate = aCartAggregate().build();

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(EscrowApiResult.PROD_VALIDATION_50000.getMessage());
    }

    @Test
    public void testValidate_판매중지_품절() {
        Prod product = aProduct().withSaleStatus(SaleStatus.STOP).build();
        CartAggregate aggregate = aCartAggregate().build();

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(EscrowApiResult.PROD_VALIDATION_50004.getMessage());
    }

    @Test
    public void testValidate_판매종료() {
        Prod product = aProduct().withSaleStatus(SaleStatus.CLOSE).build();
        CartAggregate aggregate = aCartAggregate().build();

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(EscrowApiResult.PROD_VALIDATION_50003.getMessage());
    }

    @Test
    public void testValidate_장바구니제한_장바구니담기() {
        Prod product = aProduct().basketLimit().build();
        CartAggregate aggregate = aCartAggregate().build();

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(PROD_VALIDATION_50008.getMessage());
    }

    @Test
    public void testValidate_장바구니제한_직접구매() {
        Prod product = aProduct().basketLimit().build();
        CartAggregate aggregate = aCartAggregate()
                .withRequest(anRequest().directOrder()).build();

        validator.validate(product, aggregate);
    }

    @Test
    public void testValidate_장바구니제한_직접구매_딜구매() {
        Prod product = aProduct().basketLimit().build();
        CartAggregate aggregate = aCartAggregate().withRequest(anRequest().directOrder().deal()).build();

        validator.validate(product, aggregate);
    }
}
