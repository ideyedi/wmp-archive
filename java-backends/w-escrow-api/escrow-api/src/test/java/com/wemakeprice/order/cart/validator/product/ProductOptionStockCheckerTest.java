package com.wemakeprice.order.cart.validator.product;

import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import com.wemakeprice.order.cart.validator.CartAggregate;
import com.wemakeprice.order.product.ProductType;
import com.wemakeprice.order.stock.crawling.ProductDetailStockCrawlingFaker;
import com.wemakeprice.order.stock.StockService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50011;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50014;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50025;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50027;
import static com.wemakeprice.order.builder.cart.CartAggregateBuilder.aCartAggregate;
import static com.wemakeprice.order.builder.cart.CartOptionSaveBuilder.aCartOption;
import static com.wemakeprice.order.builder.cart.DealCartSaveBuilder.anRequest;
import static com.wemakeprice.order.builder.cart.ProdCartSaveBuilder.anItem;
import static com.wemakeprice.order.builder.product.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ProductOptionStockCheckerTest {

    @InjectMocks
    private ProductOptionStockChecker validator;
    @Mock
    private ProductDetailStockCrawlingFaker productDetailStockCrawlingFaker;
    @Mock
    private StockService stockService;

    private long productNo = 331;
    private long optionNo = 3331;

    @Test
    public void testCanApply() {
        Prod product = aProduct().withProductType(ProductType.E_TICKET).build();
        assertThat(validator.canApply(product, aCartAggregate().build())).isTrue();
    }

    @Test
    public void testCanApply_마트상품() {
        Prod product = aProduct().withProductType(ProductType.MART).build();
        assertThat(validator.canApply(product, aCartAggregate().build())).isFalse();
    }

    @Test
    public void testValidate_바로구매() {
        long twoOptionNo = 1001;
        Prod product = aProduct().withProductNo(productNo).build();
        CartAggregate aggregate = aCartAggregate()
                .withRequest(
                        anRequest().directOrder().deal().withItem(anItem().withProductNo(productNo).withOption(
                                aCartOption().optNo(optionNo).quantity(2), aCartOption().optNo(optionNo).quantity(1),
                                aCartOption().optNo(twoOptionNo).quantity(2)
                        ))
                ).build();

        given(stockService.getStockSell(product, optionNo)).willReturn(aStock(3));
        given(stockService.getStockSell(product, twoOptionNo)).willReturn(aStock(3));

        validator.validate(product, aggregate);

        verify(stockService).getStockSell(product, optionNo);
        verify(stockService).getStockSell(product, twoOptionNo);
    }

    @Test
    public void testValidate_장바구니담기_요청수량재고체크() {
        long twoOptionNo = 1001;
        Prod product = aProduct().withProductNo(productNo).build();
        CartAggregate aggregate = aCartAggregate()
                .withRequest(
                        anRequest().withItem(anItem().withProductNo(productNo).withOption(
                                aCartOption().optNo(optionNo).quantity(2), aCartOption().optNo(optionNo).quantity(1),
                                aCartOption().optNo(twoOptionNo).quantity(2)
                        ))
                ).build();

        given(stockService.getStockSell(product, optionNo)).willReturn(aStock(1));
        given(stockService.getStockSell(product, twoOptionNo)).willReturn(aStock(1));

        validator.validate(product, aggregate);

        verify(stockService).getStockSell(product, optionNo);
        verify(stockService).getStockSell(product, twoOptionNo);
    }

    @Test
    public void testValidate_재고_null() {
        Prod product = aProduct().withProductNo(productNo).build();
        CartAggregate aggregate = aCartAggregate()
                .withRequest(
                        anRequest().withItem(anItem().withProductNo(productNo)
                                .withOption(aCartOption().optNo(optionNo)))
                ).build();

        given(stockService.getStockSell(product, optionNo)).willReturn(null);

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50027);
    }

    @Test
    public void testValidate_최소구매수량제한보다_재고적음() {
        Prod product = aProduct().withProductNo(productNo).purchaseMin(20).build();
        CartAggregate aggregate = aCartAggregate()
                .withRequest(
                        anRequest().directOrder().withItem(anItem().withProductNo(productNo)
                                .withOption(aCartOption().optNo(optionNo)))
                ).build();

        given(stockService.getStockSell(product, optionNo)).willReturn(aStock(10));

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50011)
                .hasMessage("판매되지 않는 상품은 구매할 수 없으며, 선택 내역에서 삭제됩니다.");
    }

    @Test
    public void testValidate_바로구매_재고정상() {
        Prod product = aProduct().withProductNo(productNo).build();
        CartAggregate aggregate = aCartAggregate()
                .withRequest(
                        anRequest().directOrder().withItem(anItem().withProductNo(productNo)
                                .withOption(aCartOption().optNo(optionNo)))
                ).build();

        given(stockService.getStockSell(product, optionNo)).willReturn(aStock(10));

        validator.validate(product, aggregate);
    }

    @Test
    public void testValidate_바로구매_재고없음() {
        Prod product = aProduct().withProductNo(productNo).build();
        CartAggregate aggregate = aCartAggregate()
                .withRequest(
                        anRequest().directOrder().withItem(anItem().withProductNo(productNo)
                                .withOption(aCartOption().optNo(optionNo).quantity(2)))
                ).build();

        given(stockService.getStockSell(product, optionNo)).willReturn(aStock(1));

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50014)
                .hasMessage("남은 수량 1 개 보다 초과 구매할 수 없습니다.");
    }

    @Test
    public void testValidate_바로구매_재고없음_딜() {
        Prod product = aProduct().withProductNo(productNo).withProductName("상품명").build();
        CartAggregate aggregate = aCartAggregate()
                .withRequest(
                        anRequest().directOrder().deal().withItem(anItem().withOption(aCartOption().optNo(optionNo).quantity(2)).withProductNo(productNo))
                ).build();

        given(stockService.getStockSell(product, optionNo)).willReturn(aStock(1));

        assertThatThrownBy(() -> validator.validate(product, aggregate))
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50025)
                .hasMessage("남은 수량 1 개 보다 초과 구매할 수 없습니다.\n상품명");
    }

    private StockSell aStock(int remainQty) {
        StockSell stockSell = new StockSell();
        stockSell.setRemainQty(remainQty);
        return stockSell;
    }
}