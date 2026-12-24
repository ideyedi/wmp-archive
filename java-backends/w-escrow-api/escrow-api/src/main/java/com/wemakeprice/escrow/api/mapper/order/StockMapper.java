package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.order.BusinessDay;
import com.wemakeprice.escrow.common.dto.stock.StockBuy;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;


@EscrowMasterConnection
public interface StockMapper {
    void createStockSell(StockSell stockSell);
    void createStockBuy(StockBuy stockBuy);
    StockSell selectStockSell(Map<String, Object> map);
    int selectStockBuy(long stockSellNo);
    StockBuy selectStockBuyKey(long stockBuyNo);
    void updateStockBuy(Map<String, Object> objectMap);
    String selectDeleyShipDate(Map<String, Object> objectMap);
    void updateStockSellByList(@Param("prodNo") long prodNo, @Param("chgDt") String chgDt, @Param("stockSellList") List<StockSell> stockSellList);
    void updateStockSell(@Param("prodNo") long prodNo, @Param("chgDt") String chgDt, @Param("optNo") long optNo);
    void createStockSellByList(@Param("list") List<StockSell> stockSellList);
    List<BusinessDay> selectBusinessDayList(@Param("today") String today, @Param("releaseDay") int releaseDay);
}
