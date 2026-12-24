package com.wemakeprice.order.cart.validator.product;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import com.wemakeprice.order.cart.validator.CartAggregate;
import com.wemakeprice.order.product.ProductType;
import com.wemakeprice.order.stock.crawling.ProductDetailStockCrawlingFaker;
import com.wemakeprice.order.stock.StockService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50011;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50014;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50025;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50027;

@Component
@AllArgsConstructor
public class ProductOptionStockChecker implements CartProductValidator {
    private StockService stockService;
    private ProductDetailStockCrawlingFaker productDetailStockCrawlingFaker;

    @Override
    public boolean canApply(Prod product, CartAggregate cartAggregate) {
        return ProductType.MART != product.getProductType();
    }

    @Override
    public void validate(Prod product, CartAggregate aggregate) {
        /** 일반상품 재고 체크 */
        List<CartOptionSave> cartOptionSaveList = aggregate.getOptionByProductNo(product.getProdNo());
        /* 구매하기 Action Validation */
        //상품관련 구매하기 validation
        Map<Long, List<CartOptionSave>> cartOptionGroup = cartOptionSaveList.stream()
                .collect(Collectors.groupingBy(CartOptionSave::getOptNo));

        for (Map.Entry<Long, List<CartOptionSave>> entry : cartOptionGroup.entrySet()) {
            checkStock(product, entry, aggregate);
        }
    }

    private void checkStock(Prod product, Map.Entry<Long, List<CartOptionSave>> entry, CartAggregate aggregate) {
        long optionNo = entry.getKey();

        StockSell stockSell = stockService.getStockSell(product, optionNo);
        if (StringUtils.isEmpty(stockSell)) {
            //재고정보가 주문에 없을경우
            throw new CartValidationException(PROD_VALIDATION_50027, PROD_VALIDATION_50027.getMessage(), product.getBasic().getProdNo(), optionNo);
        }

        //7.상품 재고수량 < 상품의 최소구매수량
        int remainQty = stockSell.getRemainQty();
        if (remainQty < product.getSale().getPurchaseMinCount()) {
            throw new CartValidationException(PROD_VALIDATION_50011, PROD_VALIDATION_50011.getMessage(), product.getProdNo(), optionNo, aggregate.getCartOrPurchaseMsg());
        }

        if (!aggregate.isDirectOrder()) {
            return;
        }
        int totProdQty = entry.getValue().stream().mapToInt(CartOptionSave::getQty).sum();
        //12.상품구매수량 > 상품재고수량
        if (totProdQty > remainQty) {
            if (aggregate.isDeal()) {
                productDetailStockCrawlingFaker.throwFakeDealStockIfCrawling(aggregate.isMember(), totProdQty, remainQty, product.getProdNo(), product.getBasic().getProdNm(), optionNo);
                String[] msg = new String[]{Integer.toString(remainQty), product.getBasic().getProdNm()};
                throw new CartValidationException(PROD_VALIDATION_50025, PROD_VALIDATION_50025.getMessage(), product.getBasic().getProdNo(), optionNo, remainQty, msg);
            } else {
                productDetailStockCrawlingFaker.throwFakeProdStockIfCrawling(aggregate.isMember(), totProdQty, remainQty, product.getProdNo(), optionNo);
                String[] msg = new String[]{Integer.toString(remainQty)};
                throw new CartValidationException(PROD_VALIDATION_50014, PROD_VALIDATION_50014.getMessage(), product.getBasic().getProdNo(), optionNo, remainQty, msg);
            }
        }
    }
}
