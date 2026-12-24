package com.wemakeprice.order.cart.validator.product;

import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.order.cart.validator.CartAggregate;
import com.wemakeprice.order.cart.validator.product.option.OptionUseValidator;
import com.wemakeprice.order.cart.validator.product.option.TextOptionValidator;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
public class ProductOptionValidator implements CartProductValidator {
    private OptionUseValidator optionUseValidator;

    private TextOptionValidator textOptionValidator;

    @Override
    public boolean canApply(Prod product, CartAggregate cartAggregate) {
        return true;
    }

    @Override
    public void validate(Prod product, CartAggregate aggregate) {
        /** 옵션관련 제약 사항 체크 **/
        List<CartOptionSave> cartOptionSaveList = aggregate.getOptionByProductNo(product.getProdNo());

        for (CartOptionSave cartOptionSave : cartOptionSaveList) {
            checkOption(product, aggregate, cartOptionSave);
        }
    }

    private void checkOption(Prod prod, CartAggregate aggregate, CartOptionSave cartOptionSave) {
        /** 옵션일경우만 **/
        optionUseValidator.validate(prod, aggregate, cartOptionSave);
        textOptionValidator.validate(prod, cartOptionSave);
    }

}
