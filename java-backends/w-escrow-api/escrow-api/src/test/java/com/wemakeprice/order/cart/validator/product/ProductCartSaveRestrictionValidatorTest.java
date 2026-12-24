package com.wemakeprice.order.cart.validator.product;

import com.wemakeprice.escrow.api.service.mart.MartProdValidationService;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.order.cart.validator.CartAggregate;
import com.wemakeprice.order.product.MallType;
import com.wemakeprice.order.product.ProductType;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50037;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50050;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50051;
import static com.wemakeprice.order.builder.UserBuilder.anUser;
import static com.wemakeprice.order.builder.cart.CartAggregateBuilder.aCartAggregate;
import static com.wemakeprice.order.builder.product.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ProductCartSaveRestrictionValidatorTest {
    @InjectMocks
    private ProductCartSaveRestrictionValidator validator;

    @Mock
    private MartProdValidationService martProdValidationService;

    @Test
    public void testCanApply_장바구니담기() {
        assertThat(validator.canApply(null, aCartAggregate().build())).isTrue();
    }

    @Test
    public void testCanApply_바로구매() {
        assertThat(validator.canApply(null, aCartAggregate().directOrder().build())).isFalse();
    }

    @Test
    public void testValidate_마트상품() {
        Prod product = aProduct().withProductType(ProductType.MART).build();
        CartAggregate aggregate = aCartAggregate().build();
        validator.validate(product, aggregate);

        verify(martProdValidationService).validateForCartAndPurchase(product, aggregate.getUser());
    }

    @Test
    public void testValidate_비즈몰() {
        Prod product = aProduct().withMallType(MallType.BIZ).build();
        CartAggregate aggregate = aCartAggregate().withUser(anUser().userType(Constants.USER_TYPE_3)).build();

        validator.validate(product, aggregate);
    }

    @Test
    public void testValidate_비즈몰_일반회원구매불가() {
        Prod product = aProduct().withMallType(MallType.BIZ).build();
        CartAggregate aggregate = aCartAggregate().withUser(anUser().userType(Constants.USER_TYPE_6)).build();

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50050);
    }

    @Test
    public void testValidate_본인인증() {
        Prod product = aProduct().withMallType(MallType.ICP).build();
        CartAggregate aggregate = aCartAggregate().build();

        validator.validate(product, aggregate);
    }

    @Test
    public void testValidate_본인인증_비회원() {
        Prod product = aProduct().withMallType(MallType.ICP).build();
        CartAggregate aggregate = aCartAggregate().nonmember().build();

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50037);
    }

    @Test
    public void testValidate_본인인증_사업자() {
        Prod product = aProduct().withMallType(MallType.ICP).build();
        CartAggregate aggregate = aCartAggregate().withUser(anUser().userType(Constants.USER_TYPE_3)).build();

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50051)
                .hasMessage("일반 고객님만 구매 가능합니다.");
    }
}