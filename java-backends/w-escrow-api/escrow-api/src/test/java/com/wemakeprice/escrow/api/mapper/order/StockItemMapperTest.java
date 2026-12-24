package com.wemakeprice.escrow.api.mapper.order;

import com.google.common.collect.Sets;
import com.wemakeprice.escrow.AbstractRepositoryTest;
import com.wemakeprice.escrow.api.service.stock.item.ClaimStockBuyRequest;
import com.wemakeprice.escrow.api.service.stock.item.CompleteStockRequest;
import com.wemakeprice.escrow.api.service.stock.item.StockSellNoAndQuantity;
import com.wemakeprice.escrow.api.service.stock.item.StockSellWithBuyQuantity;
import com.wemakeprice.escrow.api.service.stock.item.StockStatus;
import com.wemakeprice.escrow.common.dto.stock.StockBuy;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class StockItemMapperTest extends AbstractRepositoryTest {
    @Autowired
    private StockItemMapper stockItemMapper;

    @Autowired
    private StockMapper stockMapper;

    @Test
    public void testCompleteStock() {

        long stockBuyNo = createStockBuy(2);
        long stockBuyNo2 = createStockBuy(3);

        CompleteStockRequest completeStock = CompleteStockRequest.create(Sets.newHashSet(stockBuyNo, stockBuyNo2));
        stockItemMapper.completeStock(completeStock);

        assertThat(stockMapper.selectStockBuyKey(stockBuyNo).getBuyStatus()).isEqualTo(StockStatus.COMPLETE.getCode());
        assertThat(stockMapper.selectStockBuyKey(stockBuyNo2).getBuyStatus()).isEqualTo(StockStatus.COMPLETE.getCode());
    }

    @Test
    public void testSelectStockSellsByStockBuyNos() {
        long stockSellNo1 = createStockSell(100);
        long stockSellNo2 = createStockSell(200);

        long stockBuyNo1 = createStockBuyWithStockSellNo(stockSellNo1);
        long stockBuyNo2 = createStockBuyWithStockSellNo(stockSellNo2);

        List<StockSell> result = stockItemMapper.selectStockSellsByStockBuyNos(Sets.newHashSet(stockBuyNo1, stockBuyNo2));

        assertThat(result.size()).isEqualTo(2);
        assertThat(result.get(0).getStockSellNo()).isEqualTo(stockSellNo1);
        assertThat(result.get(0).getSellQty()).isEqualTo(100);
        assertThat(result.get(1).getStockSellNo()).isEqualTo(stockSellNo2);
        assertThat(result.get(1).getSellQty()).isEqualTo(200);
    }

    @Test
    public void testSelectBuyQuantities() {

        long stockSellNo1 = createStockSell(100);
        StockSell stockSell1 = new StockSell();
        stockSell1.setStockSellNo(stockSellNo1);

        createStockBuyWithStockSellNo(stockSellNo1);
        createStockBuyWithStockSellNo(stockSellNo1);

        long stockSellNo2 = createStockSell(200);
        StockSell stockSell2 = new StockSell();
        stockSell2.setStockSellNo(stockSellNo2);

        createStockBuyWithStockSellNo(stockSellNo2);

        List<StockSellNoAndQuantity> result = stockItemMapper.selectBuyQuantities(Lists.newArrayList(stockSell1, stockSell2));

        assertThat(result.size()).isEqualTo(2);
        assertThat(result.get(0).getStockSellNo()).isEqualTo(stockSellNo1);
        assertThat(result.get(0).getBuyQuantity()).isEqualTo(2);

        assertThat(result.get(1).getStockSellNo()).isEqualTo(stockSellNo2);
        assertThat(result.get(1).getBuyQuantity()).isEqualTo(1);
    }

    @Test
    public void testChangeBuyQuantities() {
        long stockSellNo1 = createStockSell(100);
        StockSell stockSell1 = new StockSell();
        stockSell1.setStockSellNo(stockSellNo1);

        long stockSellNo2 = createStockSell(200);
        StockSell stockSell2 = new StockSell();
        stockSell2.setStockSellNo(stockSellNo2);

        stockItemMapper.changeRemainQuantities(Lists.newArrayList(
                new StockSellWithBuyQuantity(stockSell1, 2),
                new StockSellWithBuyQuantity(stockSell2, 100)));


        List<StockSell> updated = stockItemMapper.selectStockSellsByStockSellNos(Sets.newHashSet(stockSellNo1, stockSellNo2));

        assertThat(updated.get(0).getRemainQty()).isEqualTo(98);
        assertThat(updated.get(1).getRemainQty()).isEqualTo(100);
    }

    @Test
    public void testSelectStockBuyByClaimStockCancelRequest() {
        ClaimStockBuyRequest request = new ClaimStockBuyRequest(17434674L, 3091328L);
        StockBuy stockBuy = stockItemMapper.selectStockBuyByClaimStockBuyRequest(request);

        assertThat(stockBuy.getStockBuyNo()).isEqualTo(73190L);
    }

    @Test
    public void testSelectStockSellByOrderOptNo() {
        StockSell stockSell = stockItemMapper.selectStockSellByOrderOptNo(67857L);
        assertThat(stockSell.getStockSellNo()).isEqualTo(2089338L);
        assertThat(stockSell.getProdNo()).isEqualTo(100052162L);
        assertThat(stockSell.getOptNo()).isEqualTo(3573669L);
    }

    private long createStockBuy(int buyQuantity) {
        StockBuy stockBuy = new StockBuy();
        stockBuy.setStockSellNo(1);
        stockBuy.setBuyQty(buyQuantity);
        stockBuy.setBuyStatus(StockStatus.INIT.getCode());
        stockBuy.setRegDt(DateTimeUtils.getToday());
        stockBuy.setChgDt(DateTimeUtils.getToday());
        stockBuy.setRemainChgYn("Y");

        stockMapper.createStockBuy(stockBuy);

        StockBuy insert = stockMapper.selectStockBuyKey(stockBuy.getStockBuyNo());
        assertThat(insert.getBuyQty()).isEqualTo(buyQuantity);
        assertThat(insert.getBuyStatus()).isEqualTo(StockStatus.INIT.getCode());
        return stockBuy.getStockBuyNo();
    }

    private long createStockBuyWithStockSellNo(long stockSellNo) {
        StockBuy stockBuy = new StockBuy();
        stockBuy.setStockSellNo(stockSellNo);
        stockBuy.setBuyQty(1);
        stockBuy.setBuyStatus(StockStatus.COMPLETE.getCode());
        stockBuy.setRegDt(DateTimeUtils.getToday());
        stockBuy.setChgDt(DateTimeUtils.getToday());
        stockBuy.setRemainChgYn("Y");

        stockMapper.createStockBuy(stockBuy);

        return stockBuy.getStockBuyNo();
    }

    private long createStockSell(int sellQuantity) {
        StockSell stockSell = new StockSell();
        stockSell.setProdNo(1);
        stockSell.setOptNo(2);
        stockSell.setSellQty(sellQuantity);
        stockSell.setUseYn("Y");
        stockSell.setRegDt(DateTimeUtils.getToday());
        stockSell.setChgDt(DateTimeUtils.getToday());
        stockMapper.createStockSell(stockSell);

        return stockSell.getStockSellNo();
    }
}