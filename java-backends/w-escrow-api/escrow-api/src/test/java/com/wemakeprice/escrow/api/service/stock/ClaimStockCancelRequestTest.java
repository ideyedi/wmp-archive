package com.wemakeprice.escrow.api.service.stock;

import com.wemakeprice.escrow.api.service.stock.item.StockStatus;
import com.wemakeprice.escrow.common.dto.claim.ClaimOrderCancelParam;
import com.wemakeprice.escrow.common.dto.stock.StockBuy;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;


public class ClaimStockCancelRequestTest {

    @Test
    public void testCreate() {
        ClaimOrderCancelParam param = new ClaimOrderCancelParam();
        param.setClaimBundleNo(10201L);
        param.setCancelQty(100);

        StockSell stockSell = new StockSell();
        stockSell.setStockSellNo(100L);
        stockSell.setUseYn("Y");
        ClaimStockCancelRequest request = ClaimStockCancelRequest.create(param, stockSell);

        StockBuy created = request.createStockBuy();
        assertThat(created.getStockSellNo()).isEqualTo(stockSell.getStockSellNo());
        assertThat(created.getBuyStatus()).isEqualTo(StockStatus.COMPLETE.getCode());

        assertThat(created.getClaimBundleNo()).isEqualTo(param.getClaimBundleNo());
        assertThat(created.getBuyQty()).isEqualTo(-100);
        assertThat(created.getRemainChgYn()).isEqualTo("Y");
        assertThat(created.getRegDt()).isNotBlank();
        assertThat(created.getChgDt()).isNotBlank();
    }
}