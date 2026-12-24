package com.wemakeprice.order.cart.validator.product;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.order.cart.validator.CartAggregate;
import com.wemakeprice.order.user.UserClassifyType;
import org.springframework.stereotype.Component;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50029;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50030;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50031;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50032;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50033;

/**
 * 전통주 담기/구매가능 권한 체크 비회원불가. 사업자회원, 판매자회원 불가
 */
@Component
public class ProductLocalLiquorRestrictionValidator implements CartProductValidator {
    @Override
    public boolean canApply(Prod product, CartAggregate cartAggregate) {
        return product.isLocalLiquor();
    }

    @Override
    public void validate(Prod product, CartAggregate aggregate) {
        User user = aggregate.getUser();
        String[] cartOrPurchaseMsg = aggregate.getCartOrPurchaseMsg();

        if (!user.isMember()) {
            throw CartValidationException.create(PROD_VALIDATION_50029, product.getProdNo());
        }

        //회원의 경우 사용자 분류 값 확인. 10 : 개인회원, 15 : 사업자구매회원, 20 : md, 30 : 판매자, 40 : CS
        if (user.getUserClassifyType() == UserClassifyType.SELLER) {
            throw CartValidationException.create(
                    aggregate.isDeal() ? PROD_VALIDATION_50032 : PROD_VALIDATION_50030,
                    product.getProdNo(), cartOrPurchaseMsg);
        }

        if (user.getUserClassifyType() == UserClassifyType.BUSINESS) {
            throw CartValidationException.create(
                    aggregate.isDeal() ? PROD_VALIDATION_50033 : PROD_VALIDATION_50031,
                    product.getProdNo(), cartOrPurchaseMsg);
        }
    }
}
