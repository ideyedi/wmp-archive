package com.wemakeprice.order.cart.validator;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.order.product.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50017;

@Component
@RequiredArgsConstructor
public class CartAggregator {

    private final UserInfoService userInfoService;
    private final ProductService productService;

    public CartAggregate create(DealCartSave dealCartSave) throws CartValidationException {

        User user = userInfoService.userInfo(dealCartSave.getMid()); //회원만조회(정합성 체크되지 않은 mid)

        List<Prod> products = productService.getProducts(dealCartSave, user);

        if (CollectionUtils.isEmpty(products)) {
            throw new CartValidationException(PROD_VALIDATION_50017, PROD_VALIDATION_50017.getMessage());
        }

        return new CartAggregate(dealCartSave, user, products);
    }
}
