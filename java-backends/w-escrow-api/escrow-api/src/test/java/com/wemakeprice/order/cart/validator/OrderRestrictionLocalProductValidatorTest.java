package com.wemakeprice.order.cart.validator;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import org.junit.Test;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50046;
import static com.wemakeprice.order.builder.cart.CartAggregateBuilder.aCartAggregate;
import static com.wemakeprice.order.builder.cart.CartOptionSaveBuilder.aCartOption;
import static com.wemakeprice.order.builder.cart.DealCartSaveBuilder.anRequest;
import static com.wemakeprice.order.builder.cart.ProdCartSaveBuilder.anItem;
import static com.wemakeprice.order.builder.product.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class OrderRestrictionLocalProductValidatorTest {
    private OrderRestrictionLocalProductValidator validator = new OrderRestrictionLocalProductValidator();

    @Test
    public void testCanApply() {
        CartAggregate aggregate = aCartAggregate().nonmember()
                .withProducts(aProduct().local()).build();

        assertThat(validator.canApply(aggregate)).isTrue();
    }

    @Test
    public void testCanApply_eticket() {
        CartAggregate aggregate = aCartAggregate().nonmember()
                .withProducts(aProduct().eTicket()).build();

        assertThat(validator.canApply(aggregate)).isFalse();
    }

    @Test
    public void testValidate_지역상품_비회원() {
        CartAggregate aggregate = aCartAggregate().nonmember()
                .withProducts(aProduct().local()).build();

        assertThatThrownBy(() -> validator.validate(aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(PROD_VALIDATION_50046.getMessage());
    }

    @Test
    public void testValidate_지역상품_30개_초과() {
        long localProduct = 3;
        CartAggregate aggregate = aCartAggregate().member()
                .withRequest(anRequest().directOrder().withItem(anItem().withProductNo(localProduct)
                        .withOption(aCartOption().quantity(31))))
                .withProducts(
                        aProduct().withProductNo(localProduct).local()
                ).build();

        assertThatThrownBy(() -> validator.validate(aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasMessage("최대 30개 까지만 구매가능한 상품입니다.");
    }

}