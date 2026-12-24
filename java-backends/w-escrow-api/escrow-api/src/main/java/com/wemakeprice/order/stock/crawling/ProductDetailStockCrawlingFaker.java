package com.wemakeprice.order.stock.crawling;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.order.cart.validator.CartAggregate;
import com.wemakeprice.order.product.SelectedOption;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50014;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50016;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50025;

/**
 * 상품상세 재고를 크롤링하는 비회원 유저에게 가짜 재고값을 준다
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductDetailStockCrawlingFaker {
    private final StockFakeDecider decider;
    private final StockFakeGenerator generator;

    public void throwFakeOptionStockIfCrawling(CartAggregate aggregate, SelectedOption selectedOption, Prod product, long requestedTotalQty, long remainQty){
        if(decider.passOnProductDetail(aggregate.isMember(), requestedTotalQty, remainQty)){
            return;
        }

        int fakeStock = generator.generateFakeStockOnProductDetail();
        String[] msg = getMessage(aggregate, selectedOption, product, fakeStock);
        throw new CartValidationException(PROD_VALIDATION_50016, PROD_VALIDATION_50016.getMessage(), product.getProdNo(), selectedOption.getOptionNo(), fakeStock, msg);
    }


    public void throwFakeProdStockIfCrawling(boolean isMember, long requestedTotalQty, long remainQty, long productNo, long optionNo){
        if(decider.passOnProductDetail(isMember, requestedTotalQty, remainQty)){
            return;
        }

        int fakeStock = generator.generateFakeStockOnProductDetail();
        String[] msg = new String[]{Integer.toString(fakeStock)};
        throw new CartValidationException(PROD_VALIDATION_50014, PROD_VALIDATION_50014.getMessage(), productNo, optionNo, fakeStock, msg);
    }

    public void throwFakeDealStockIfCrawling(boolean isMember, long requestedTotalQty, long remainQty, long productNo, String prodNm, long optionNo){
        if(decider.passOnProductDetail(isMember, requestedTotalQty, remainQty)){
            return;
        }

        int fakeStock = generator.generateFakeStockOnProductDetail();
        String[] msg = new String[]{Integer.toString(fakeStock), prodNm};
        throw new CartValidationException(PROD_VALIDATION_50025, PROD_VALIDATION_50025.getMessage(), productNo, optionNo, fakeStock, msg);
    }


    private String[] getMessage(CartAggregate aggregate, SelectedOption selectedOption, Prod product, int fakeStock) {
        StringBuilder sb = new StringBuilder();
        sb.append("(");
        if (aggregate.isDeal()) {
            sb.append(product.getBasic().getProdNm());
            sb.append(" | ");
        }
        sb.append(String.join(" | ", selectedOption.getValues()));
        sb.append(")");
        return new String[]{Integer.toString(fakeStock), sb.toString()};
    }
}
