package com.wemakeprice.order.cart.validator.product.option;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.order.cart.validator.CartAggregate;
import com.wemakeprice.order.stock.crawling.ProductDetailStockCrawlingFaker;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50009;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50010;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50016;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50018;
import static com.wemakeprice.order.builder.cart.CartAggregateBuilder.aCartAggregate;
import static com.wemakeprice.order.builder.cart.CartOptionSaveBuilder.aCartOption;
import static com.wemakeprice.order.builder.cart.DealCartSaveBuilder.anRequest;
import static com.wemakeprice.order.builder.product.OptionBuilder.anOption;
import static com.wemakeprice.order.builder.product.OptionValueBuilder.anOptionValue;
import static com.wemakeprice.order.builder.product.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@RunWith(MockitoJUnitRunner.class)
public class OptionUseValidator_2Depth_Test {
    @Mock
    private ProductDetailStockCrawlingFaker productDetailStockCrawlingFaker;

    @InjectMocks
    private OptionUseValidator validator;

    @Test
    public void testValidate_2Depth_매칭되는_옵션정보없음() {
        Prod product = aProduct().withOption(
                anOption().optDepth(2).values(anOptionValue().values(
                        anOptionValue()))
        ).build();

        CartAggregate aggregate = aCartAggregate().build();
        CartOptionSave cartOption = aCartOption().optNo(11).build();
        assertThatThrownBy(() -> validator.validate(product, aggregate, cartOption))
                .isInstanceOf(CartValidationException.class)
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50018)
                .hasMessage(PROD_VALIDATION_50018.getMessage());
    }

    @Test
    public void testValidate_2Depth_전시상태아님() {
        Prod product = aProduct().withOption(
                anOption().optDepth(2).values(anOptionValue().values(
                        anOptionValue().optNo(2).display(false))
                )
        ).build();

        CartAggregate aggregate = aCartAggregate().build();
        CartOptionSave cartOption = aCartOption().optNo(2).build();
        assertThatThrownBy(() -> validator.validate(product, aggregate, cartOption))
                .isInstanceOf(CartValidationException.class)
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50009)
                .hasMessage(PROD_VALIDATION_50009.getMessage());
    }

    @Test
    public void testValidate_2Depth_품절() {
        Prod product = aProduct().withOption(
                anOption().optDepth(2).values(anOptionValue().values(
                        anOptionValue().optNo(2).outOfStock())
                )
        ).build();

        CartAggregate aggregate = aCartAggregate().build();
        CartOptionSave cartOption = aCartOption().optNo(2).build();
        assertThatThrownBy(() -> validator.validate(product, aggregate, cartOption))
                .isInstanceOf(CartValidationException.class)
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50010)
                .hasMessage(PROD_VALIDATION_50010.getMessage());
    }

    @Test
    public void testValidate_2Depth_구매_재고부족() {
        Prod product = aProduct().withOption(
                anOption().optDepth(2).values(anOptionValue().optVal("옵션1").values(
                        anOptionValue().optNo(2).stockCount(1).optVal("옵션2"))
                )
        ).build();

        CartAggregate aggregate = aCartAggregate().withRequest(anRequest().directOrder()).build();
        CartOptionSave cartOption = aCartOption().optNo(2).quantity(2).build();
        assertThatThrownBy(() -> validator.validate(product, aggregate, cartOption))
                .isInstanceOf(CartValidationException.class)
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50016)
                .hasMessage("남은 수량 1 개 보다 초과 구매할 수 없습니다.\n(옵션1 | 옵션2)");
    }

    @Test
    public void testValidate_2Depth_구매_재고부족_딜() {
        Prod product = aProduct().withProductName("상품명").withOption(
                anOption().optDepth(2).values(anOptionValue().optVal("옵션1").values(
                        anOptionValue().optNo(2).stockCount(1).optVal("옵션2"))
                )
        ).build();

        CartAggregate aggregate = aCartAggregate().withRequest(anRequest().directOrder().deal()).build();
        CartOptionSave cartOption = aCartOption().optNo(2).quantity(2).build();
        assertThatThrownBy(() -> validator.validate(product, aggregate, cartOption))
                .isInstanceOf(CartValidationException.class)
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50016)
                .hasMessage("남은 수량 1 개 보다 초과 구매할 수 없습니다.\n(상품명 | 옵션1 | 옵션2)");
    }

    @Test
    public void testValidate_2Depth_장바구니담기_재고가없어도_정상() {
        Prod product = aProduct().withOption(
                anOption().optDepth(2).values(anOptionValue().values(anOptionValue().optNo(2).stockCount(1)))
        ).build();

        CartAggregate aggregate = aCartAggregate().build();
        CartOptionSave cartOption = aCartOption().optNo(2).quantity(2).build();
        validator.validate(product, aggregate, cartOption);
    }
}
