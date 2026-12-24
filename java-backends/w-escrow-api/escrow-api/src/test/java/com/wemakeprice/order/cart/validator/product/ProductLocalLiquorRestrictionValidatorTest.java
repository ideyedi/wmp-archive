package com.wemakeprice.order.cart.validator.product;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.order.cart.validator.CartAggregate;
import com.wemakeprice.order.user.UserClassifyType;
import org.junit.Test;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50029;
import static com.wemakeprice.order.builder.cart.CartAggregateBuilder.aCartAggregate;
import static com.wemakeprice.order.builder.cart.DealCartSaveBuilder.anRequest;
import static com.wemakeprice.order.builder.product.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


public class ProductLocalLiquorRestrictionValidatorTest {
    private ProductLocalLiquorRestrictionValidator validator = new ProductLocalLiquorRestrictionValidator();

    @Test
    public void testCanApply_localLiquor() {
        Prod product = aProduct().localLiquor().build();
        assertThat(validator.canApply(product, null)).isTrue();
    }

    @Test
    public void testCanApply_normal() {
        Prod product = aProduct().build();
        assertThat(validator.canApply(product, null)).isFalse();
    }

    @Test
    public void testValidate_정상() {
        Prod product = aProduct().build();
        CartAggregate aggregate = aCartAggregate()
                .member()
                .userClassify(UserClassifyType.NORMAL)
                .build();

        validator.validate(product, aggregate);
    }

    @Test
    public void testValidate_비회원() {
        Prod product = aProduct().build();
        CartAggregate aggregate = aCartAggregate().nonmember().build();

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(PROD_VALIDATION_50029.getMessage());
    }

    @Test
    public void testValidate_판매자() {
        Prod product = aProduct().build();
        CartAggregate aggregate = aCartAggregate().userClassify(UserClassifyType.SELLER).build();

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasMessage("판매업체 회원은 전통주 상품을 장바구니에 담을 수 없습니다.");
    }

    @Test
    public void testValidate_판매자_딜() {
        Prod product = aProduct().build();
        CartAggregate aggregate = aCartAggregate().withRequest(anRequest().deal()).userClassify(UserClassifyType.SELLER).build();

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasMessage("판매업체 회원은 전통주 상품을 장바구니에 담을 수 없으며, 선택 내역에서 삭제됩니다.");
    }

    @Test
    public void testValidate_사업자() {
        Prod product = aProduct().build();
        CartAggregate aggregate = aCartAggregate().userClassify(UserClassifyType.BUSINESS).build();

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasMessage("사업자 회원은 전통주 상품을 장바구니에 담을 수 없습니다.");
    }

    @Test
    public void testValidate_사업자_딜() {
        Prod product = aProduct().build();
        CartAggregate aggregate = aCartAggregate().withRequest(anRequest().deal()).userClassify(UserClassifyType.BUSINESS).build();

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .isInstanceOf(CartValidationException.class)
                .hasMessage("사업자 회원은 전통주 상품을 장바구니에 담을 수 없으며, 선택 내역에서 삭제됩니다.");
    }
}