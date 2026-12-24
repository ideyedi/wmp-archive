package com.wemakeprice.order.cart.validator.product;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.mapper.order.CartValidationMapper;
import com.wemakeprice.escrow.api.service.cart.PurchaseValidationService;
import com.wemakeprice.escrow.common.dto.cart.PurchaseLimitDuration;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.order.cart.validator.CartAggregate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50012;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50013;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50015;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50022;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50023;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50024;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50028;
import static com.wemakeprice.order.builder.cart.CartAggregateBuilder.aCartAggregate;
import static com.wemakeprice.order.builder.cart.CartOptionSaveBuilder.aCartOption;
import static com.wemakeprice.order.builder.cart.DealCartSaveBuilder.anRequest;
import static com.wemakeprice.order.builder.cart.ProdCartSaveBuilder.anItem;
import static com.wemakeprice.order.builder.product.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class ProductCartDirectBuyValidatorTest {
    @InjectMocks
    private ProductCartDirectBuyValidator validator;

    @Mock
    private PurchaseValidationService purchaseValidationService;

    @Mock
    private CartValidationMapper cartValidationMapper;


    @Test
    public void testCanApply_바로구매() {
        assertThat(validator.canApply(null, aCartAggregate().withRequest(anRequest().directOrder()).build())).isTrue();
    }

    @Test
    public void testCanApply_장바구니담기() {
        assertThat(validator.canApply(null, aCartAggregate().build())).isFalse();
    }

    @Test
    public void testValidate_정상() {
        long productNo = 331;
        Prod product = aProduct().withProductNo(productNo).build();
        CartAggregate aggregate = aCartAggregate()
                .withRequest(
                        anRequest().directOrder().withItem(anItem().withProductNo(productNo))
                ).build();
        validator.validate(product, aggregate);
    }

    @Test
    public void testValidate_최소구매수량미만_구매() {
        long productNo = 331;
        Prod product = aProduct().withProductNo(productNo).purchaseMin(10).build();

        CartAggregate aggregate = aCartAggregate()
                .withRequest(
                        anRequest().withItem(anItem().withProductNo(productNo)
                                .withOption(aCartOption().quantity(1))
                        )
                ).build();

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50012);
    }

    @Test
    public void testValidate_최소구매수량미만_구매_딜() {
        long productNo = 331;
        Prod product = aProduct().withProductNo(productNo).purchaseMin(10).build();

        CartAggregate aggregate = aCartAggregate()
                .withRequest(
                        anRequest().deal().withItem(anItem().withProductNo(productNo)
                                .withOption(aCartOption().quantity(1))
                        )
                ).build();

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50022);
    }

    @Test
    public void testValidate_1회_구매수량제한_통과() {
        long productNo = 331;
        Prod product = aProduct().withProductNo(productNo).purchaseLimitByOrder(1).build();

        CartAggregate aggregate = aCartAggregate()
                .withRequest(
                        anRequest().withItem(anItem().withProductNo(productNo)
                                .withOption(aCartOption().quantity(1))
                        )
                ).build();

        validator.validate(product, aggregate);
    }

    @Test
    public void testValidate_1회_구매수량제한() {
        long productNo = 331;
        Prod product = aProduct().withProductNo(productNo).purchaseLimitByOrder(1).build();

        CartAggregate aggregate = aCartAggregate()
                .withRequest(
                        anRequest().withItem(anItem().withProductNo(productNo)
                                .withOption(aCartOption().quantity(2))
                        )
                ).build();

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50013)
                .hasMessage("최대 1개 까지만 구매가능한 상품입니다.");
    }

    @Test
    public void testValidate_1회_구매수량제한_딜() {
        long productNo = 331;
        Prod product = aProduct().withProductNo(productNo).withProductName("상품명").purchaseLimitByOrder(1).build();

        CartAggregate aggregate = aCartAggregate()
                .withRequest(
                        anRequest().deal().withItem(anItem().withProductNo(productNo)
                                .withOption(aCartOption().quantity(2))
                        )
                ).build();

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50023)
                .hasMessage("최대 1개 까지만 구매가능한 상품입니다.\n상품명");
    }

    @Test
    public void testValidate_기간_구매수량제한_통과() {
        long productNo = 331;
        Prod product = aProduct().withProductNo(productNo).withProductName("상품명").purchaseLimitByPeriod(2, 30).build();

        CartAggregate aggregate = aCartAggregate()
                .withRequest(
                        anRequest().withItem(anItem().withProductNo(productNo)
                                .withOption(aCartOption().quantity(2))
                        )
                ).build();

        given(cartValidationMapper.selectOrderPurchaseLimitDurationPeriod(aggregate.getMid(), product.getProdNo(), product.getSale().getPurchaseLimitDay()))
                .willReturn(null);

        validator.validate(product, aggregate);
    }

    @Test
    public void testValidate_기간_구매수량제한_비회원() {
        long productNo = 331;
        Prod product = aProduct().withProductNo(productNo).withProductName("상품명").purchaseLimitByPeriod(2, 30).build();

        CartAggregate aggregate = aCartAggregate().nonmember()
                .withRequest(
                        anRequest().withItem(anItem().withProductNo(productNo)
                                .withOption(aCartOption().quantity(2))
                        )
                ).build();

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50028);
    }

    @Test
    public void testValidate_기간_구매수량제한() {
        long productNo = 331;
        Prod product = aProduct().withProductNo(productNo).withProductName("상품명").purchaseLimitByPeriod(2, 30).build();

        CartAggregate aggregate = aCartAggregate()
                .withRequest(
                        anRequest().withItem(anItem().withProductNo(productNo)
                                .withOption(aCartOption().quantity(2))
                        )
                ).build();

        PurchaseLimitDuration duration = new PurchaseLimitDuration();
        duration.setProdQty(1);
        given(cartValidationMapper.selectOrderPurchaseLimitDurationPeriod(aggregate.getMid(), product.getProdNo(), product.getSale().getPurchaseLimitDay()))
                .willReturn(duration);

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50015)
                .hasMessage("30일동안 최대 2개까지만 구매가능한 상품 입니다.");
    }

    @Test
    public void testValidate_기간_구매수량제한_딜() {
        long productNo = 331;
        Prod product = aProduct().withProductNo(productNo).withProductName("상품명").purchaseLimitByPeriod(2, 30).build();

        CartAggregate aggregate = aCartAggregate()
                .withRequest(
                        anRequest().deal().withItem(anItem().withProductNo(productNo)
                                .withOption(aCartOption().quantity(2))
                        )
                ).build();

        PurchaseLimitDuration duration = new PurchaseLimitDuration();
        duration.setProdQty(1);
        given(cartValidationMapper.selectOrderPurchaseLimitDurationPeriod(aggregate.getMid(), product.getProdNo(), product.getSale().getPurchaseLimitDay()))
                .willReturn(duration);

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50024)
                .hasMessage("30일동안 최대 2개까지만 구매가능한 상품 입니다.\n상품명");
    }


}