package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.api.service.stock.item.ClaimStockBuyRequest;
import com.wemakeprice.escrow.api.service.stock.item.CompleteStockRequest;
import com.wemakeprice.escrow.api.service.stock.item.StockSellNoAndQuantity;
import com.wemakeprice.escrow.api.service.stock.item.StockSellWithBuyQuantity;
import com.wemakeprice.escrow.common.dto.stock.StockBuy;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

@EscrowMasterConnection
public interface StockItemMapper {
    void completeStock(CompleteStockRequest completeStockRequest);

    List<StockSell> selectStockSellsByStockSellNos(Set<Long> stockSellNos);

    List<StockSell> selectStockSellsByStockBuyNos(Set<Long> stockBuyNos);

    List<StockSellNoAndQuantity> selectBuyQuantities(List<StockSell> stockSells);

    void changeRemainQuantities(List<StockSellWithBuyQuantity> stockSellBuyQuantities);

    void updateStockBuyVBankCancel(@Param("buyStatus") String buyStatus, @Param("purchaseNo") long purchaseNo, @Param("chgDt") String chgDt);

    StockBuy selectStockBuyByClaimStockBuyRequest(ClaimStockBuyRequest claimStockBuyRequest);

    StockSell selectStockSellByOrderOptNo(long orderOptNo);
}
