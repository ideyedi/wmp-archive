package com.wemakeprice.order.cart.validator.product;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.service.mart.MartProdValidationService;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.order.cart.validator.CartAggregate;
import com.wemakeprice.order.product.MallType;
import com.wemakeprice.order.product.ProductType;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.wemakeprice.escrow.common.Constants.USER_TYPE_3;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50037;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50050;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50051;
import static com.wemakeprice.order.LogMarker.VALIDATION_FAIL;

@Slf4j
@Component
@AllArgsConstructor
public class ProductCartSaveRestrictionValidator implements CartProductValidator {
    private MartProdValidationService martProdValidationService;

    @Override
    public boolean canApply(Prod product, CartAggregate cartAggregate) {
        return cartAggregate.isCartSave();
    }

    @Override
    public void validate(Prod product, CartAggregate aggregate) {
        /* 장바구니 담기 Action Validation */
        if (product.getProductType() == ProductType.MART) {
            martProdValidationService.validateForCartAndPurchase(product, aggregate.getUser());
            return;
        }

        Basic basic = product.getBasic();


        User user = aggregate.getUser();

        checkBizMall(basic, user);
        checkIcp(product, basic, user);
    }

    private void checkIcp(Prod product, Basic basic, User user) {
        if (!MallType.ICP.isType(basic.getMallType())) {
            return;
        }

        if (!user.isMember()) {
            log.info(VALIDATION_FAIL, "본인인증 상품 비회원 장바구니 제한 - {}", product);
            throw new CartValidationException(PROD_VALIDATION_50037, PROD_VALIDATION_50037.getMessage(), basic.getProdNo());
        }

        if (user.getUserType() == USER_TYPE_3) {
            log.info(VALIDATION_FAIL, "본인인증 상품 사업자회원 장바구니 제한 - {}", product);
            throw new CartValidationException(PROD_VALIDATION_50051, PROD_VALIDATION_50051.getMessage(), basic.getProdNo());
        }
    }

    private void checkBizMall(Basic basic, User user) {
        if (!MallType.BIZ.isType(basic.getMallType())) {
            return;
        }

        if (!user.isMember() || user.getUserType() != USER_TYPE_3) {
            log.info(VALIDATION_FAIL, "비즈몰 전용상품 일반회원 장바구니 담기 제한 - prodNo:{}", basic.getProdNo());
            throw new CartValidationException(PROD_VALIDATION_50050, PROD_VALIDATION_50050.getMessage(), basic.getProdNo());
        }
    }

}
