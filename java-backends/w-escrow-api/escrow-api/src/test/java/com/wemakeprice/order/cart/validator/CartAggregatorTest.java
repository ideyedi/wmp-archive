package com.wemakeprice.order.cart.validator;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.order.product.ProductService;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.List;

import static com.wemakeprice.order.builder.cart.DealCartSaveBuilder.aDealCartSave;
import static com.wemakeprice.order.builder.product.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class CartAggregatorTest {
    @InjectMocks
    private CartAggregator cartAggregator;

    @Mock
    private ProductService productService;

    @Mock
    private UserInfoService userInfoService;

    private User user = new User();

    private long mid = 1231;

    @Test
    public void testCreate() throws Exception {

        DealCartSave request = aDealCartSave(mid);

        given(userInfoService.userInfo(request.getMid())).willReturn(user);

        List<Prod> products = Lists.newArrayList(aProduct().build());
        given(productService.getProducts(request, user)).willReturn(products);

        CartAggregate result = cartAggregator.create(request);
        assertThat(result.getRequest()).isEqualTo(request);
        assertThat(result.getUser()).isEqualTo(user);
        assertThat(result.getProducts()).isEqualTo(products);
    }

    @Test(expected = CartValidationException.class)
    public void testCreate_empty() throws Exception {
        DealCartSave request = aDealCartSave(mid);

        given(userInfoService.userInfo(request.getMid())).willReturn(user);

        given(productService.getProducts(request, user)).willReturn(null);

        cartAggregator.create(request);
    }
}