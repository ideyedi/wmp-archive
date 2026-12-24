package com.wemakeprice.order.cart.validator.product.option;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.prod.OptionSel;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.order.cart.validator.CartAggregate;
import com.wemakeprice.order.product.SelectedOption;
import com.wemakeprice.order.stock.crawling.ProductDetailStockCrawlingFaker;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50009;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50010;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50016;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50018;

@Component
@RequiredArgsConstructor
public class OptionUseValidator {

    private final ProductDetailStockCrawlingFaker productDetailStockCrawlingFaker;

    public void validate(Prod prod, CartAggregate aggregate, CartOptionSave cartOptionSave) {
        OptionSel sel = prod.getOption().getSel();
        if (Constants.isFalse(sel.getOptUseYn())) {
            return;
        }

        SelectedOption option = sel.getSelectedOption(cartOptionSave.getOptNo());
        if (option.isEmpty()) {
            throw new CartValidationException(PROD_VALIDATION_50018, PROD_VALIDATION_50018.getMessage(), prod.getProdNo(), cartOptionSave.getOptNo(), aggregate.getCartOrPurchaseMsg());
        }

        //옵션노출여부
        //2.옵션의 노출여부='비노출', //옵션노출여부
        if (!option.isDisplay()) {
            throw new CartValidationException(PROD_VALIDATION_50009, PROD_VALIDATION_50009.getMessage(),
                    prod.getProdNo(), option.getOptionNo(), aggregate.getCartOrPurchaseMsg());
        }
        //옵션판매상태
        if (!option.isSale()) {
            throw new CartValidationException(PROD_VALIDATION_50010, PROD_VALIDATION_50010.getMessage(),
                    prod.getProdNo(), option.getOptionNo(), aggregate.getCartOrPurchaseMsg());
        }


        if (!aggregate.isDirectOrder()) {
            return;
        }

        //구매하기 Action 일경우
        int qty = cartOptionSave.getQty();
        int stockCount = option.getStockCount();
        if (qty > stockCount) {
            productDetailStockCrawlingFaker.throwFakeOptionStockIfCrawling(aggregate, option, prod, qty, stockCount);
            String[] msg = getMessage(aggregate, option, prod);
            throw new CartValidationException(PROD_VALIDATION_50016, PROD_VALIDATION_50016.getMessage(), prod.getProdNo(), option.getOptionNo(), stockCount,
                    msg);
        }
    }

    @NotNull
    private String[] getMessage(CartAggregate aggregate, SelectedOption selectedOption, Prod product) {
        StringBuilder sb = new StringBuilder();
        sb.append("(");
        if (aggregate.isDeal()) {
            sb.append(product.getBasic().getProdNm());
            sb.append(" | ");
        }
        sb.append(String.join(" | ", selectedOption.getValues()));
        sb.append(")");
        return new String[]{Integer.toString(selectedOption.getStockCount()), sb.toString()};
    }
}
