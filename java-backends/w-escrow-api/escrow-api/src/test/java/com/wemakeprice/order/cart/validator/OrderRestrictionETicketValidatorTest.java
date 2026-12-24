package com.wemakeprice.order.cart.validator;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import org.junit.Test;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50046;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50049;
import static com.wemakeprice.order.builder.cart.CartAggregateBuilder.aCartAggregate;
import static com.wemakeprice.order.builder.cart.CartOptionSaveBuilder.aCartOption;
import static com.wemakeprice.order.builder.cart.DealCartSaveBuilder.anRequest;
import static com.wemakeprice.order.builder.cart.ProdCartSaveBuilder.anItem;
import static com.wemakeprice.order.builder.product.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class OrderRestrictionETicketValidatorTest {
    private OrderRestrictionETicketValidator validator = new OrderRestrictionETicketValidator();

    @Test
    public void testCanApply() {
        CartAggregate aggregate = aCartAggregate().nonmember()
                .withProducts(aProduct().eTicket()).build();

        assertThat(validator.canApply(aggregate)).isTrue();
    }

    @Test
    public void testCanApply_normal() {
        CartAggregate aggregate = aCartAggregate().nonmember()
                .withProducts(aProduct()).build();

        assertThat(validator.canApply(aggregate)).isFalse();
    }

    @Test
    public void testValidate_etciket_success() {
        CartAggregate aggregate = aCartAggregate().member().withRequest(anRequest().directOrder())
                .withProducts(aProduct().eTicket()).build();

        validator.validate(aggregate);
    }

    @Test
    public void testValidate_eticket_상품_비회원() {
        CartAggregate aggregate = aCartAggregate().nonmember()
                .withProducts(aProduct().eTicket()).build();

        assertThatThrownBy(() -> validator.validate(aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(PROD_VALIDATION_50046.getMessage());
    }

    @Test
    public void testValidate_eticket_장바구니담기() {
        CartAggregate aggregate = aCartAggregate().member()
                .withProducts(aProduct().eTicket()).build();

        assertThatThrownBy(() -> validator.validate(aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(PROD_VALIDATION_50049.getMessage());
    }

    @Test
    public void testValidate_eticket_구매_제한수초과() {
        long eticketNo = 3;
        CartAggregate aggregate = aCartAggregate().member()
                .withRequest(anRequest().directOrder().withItem(anItem().withProductNo(eticketNo)
                        .withOption(aCartOption().quantity(31))))
                .withProducts(
                        aProduct().withProductNo(eticketNo).eTicket()
                ).build();


        assertThatThrownBy(() -> validator.validate(aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasMessage("최대 30개 까지만 구매가능한 상품입니다.");
    }
}