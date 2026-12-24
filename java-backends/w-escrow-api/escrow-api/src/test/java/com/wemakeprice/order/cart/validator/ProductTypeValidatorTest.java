package com.wemakeprice.order.cart.validator;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.api.service.mart.MartProdValidationServiceImpl;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.order.product.ProductType;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static com.wemakeprice.order.builder.UserBuilder.anUser;
import static com.wemakeprice.order.builder.cart.CartOptionSaveBuilder.aCartOption;
import static com.wemakeprice.order.builder.product.ProductBuilder.aProduct;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ProductTypeValidatorTest {
    @InjectMocks
    private ProductTypeValidator validator;

    @Mock
    private ProductTypeValidatorForETicket eTicketValidator;

    @Mock
    private ProductTypeValidatorForLocal localValidator;

    @Mock
    private MartProdValidationServiceImpl martProductValidator;

    private User user = anUser().build();

    @Test
    public void prodTypeValidation_비배송상품이_아닌경우_통과() {
        Prod prod = aProduct().withProductType(ProductType.NEW).build();

        validator.validate(prod, Lists.newArrayList(aCartOption().build()), user);
    }


    @Test
    public void prodTypeValidation_E티켓() {
        Prod prod = aProduct().withProductType(ProductType.E_TICKET).build();
        List<CartOptionSave> cartOptionSaveList = Lists.newArrayList(aCartOption().build());

        validator.validate(prod, cartOptionSaveList, user);

        verify(eTicketValidator).validate(prod, cartOptionSaveList, user.getMid());
    }

    @Test
    public void prodTypeValidation_Local() {
        Prod prod = aProduct().withProductType(ProductType.LOCAL).build();
        List<CartOptionSave> cartOptionSaveList = Lists.newArrayList(aCartOption().build());

        validator.validate(prod, cartOptionSaveList, user);

        verify(localValidator).validate(prod, cartOptionSaveList, user.getMid());
    }

    @Test
    public void prodTypeValidation_mart() {
        Prod prod = aProduct().withProductType(ProductType.MART).build();
        List<CartOptionSave> cartOptionSaveList = Lists.newArrayList(aCartOption().build());

        validator.validate(prod, cartOptionSaveList, user);

        verify(martProductValidator).validateForCartAndPurchase(prod, user);
    }
}
