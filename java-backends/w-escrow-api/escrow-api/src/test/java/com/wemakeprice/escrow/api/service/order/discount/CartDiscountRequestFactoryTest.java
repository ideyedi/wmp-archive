package com.wemakeprice.escrow.api.service.order.discount;

import com.wemakeprice.escrow.common.dto.cart.Cart;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.List;

import static com.wemakeprice.order.cart.builder.CartBuilder.aCart;
import static org.assertj.core.api.Assertions.assertThat;

public class CartDiscountRequestFactoryTest {
    private CartDiscountRequestFactory factory = new CartDiscountRequestFactory();

    @Test
    public void testCreate() {
        List<Cart> carts = Lists.newArrayList(
                aCart().productNo(10).category(1, 2, 3, 4).build(),
                aCart().productNo(11).build()
        );
        long mid = 12L;
        long affiliateCd = 20L;

        CartDiscountRequest result = factory.create(carts, mid, affiliateCd);

        assertThat(result.getBenefitForOrderSetDto().getMid()).isEqualTo(mid);
        assertThat(result.getBenefitForOrderSetDto().getChannelId()).isEqualTo(affiliateCd);

        assertThat(result.getItems().size()).isEqualTo(2);

        assertThat(result.getItems().get(0).getProdNo()).isEqualTo(10);
        assertThat(result.getItems().get(0).getLcateCd()).isEqualTo(1);
        assertThat(result.getItems().get(0).getMcateCd()).isEqualTo(2);
        assertThat(result.getItems().get(0).getScateCd()).isEqualTo(3);
        assertThat(result.getItems().get(0).getDcateCd()).isEqualTo(4);

        assertThat(result.getItems().get(1).getProdNo()).isEqualTo(11);

        assertThat(result.getBenefitForOrderSetDto().getBenefitForOrderByProdSetDtoList().size()).isEqualTo(2);
        assertThat(result.getBenefitForOrderSetDto().getBenefitForOrderByProdSetDtoList().get(0).getProdNo()).isEqualTo(10);
        assertThat(result.getBenefitForOrderSetDto().getBenefitForOrderByProdSetDtoList().get(0).getLcate()).isEqualTo(1);
        assertThat(result.getBenefitForOrderSetDto().getBenefitForOrderByProdSetDtoList().get(0).getMcate()).isEqualTo(2);
    }
}