package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterMqConnection;
import com.wemakeprice.escrow.common.dto.order.OrderMemberExtInfo;
import com.wemakeprice.escrow.common.dto.payment.MemberCashReceipt;
import com.wemakeprice.escrow.common.dto.payment.RecentlyMemberMethod;
import com.wemakeprice.escrow.common.dto.stock.PurchaseStock;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@EscrowMasterMqConnection
public interface MqMapper {
    int selectStockSellCount(long prodNo);

    void createRecentlyMemberMethod(RecentlyMemberMethod recentlyMemberMethod);

    int updateCartPathSeedOrderYn(@Param("cartPathNo") long cartPathNo, @Param("comment") String comment);

    void createMemberCashReceipt(MemberCashReceipt memberCashReceipt);

    void createOrderMemberExtInfo(OrderMemberExtInfo orderMemberExtInfo);

    List<PurchaseStock> selectPurchaseStock(@Param("prodNoList")List<Long> prodNoList);

    void insertPurchaseStock(@Param("purchaseStock") PurchaseStock purchaseStock, @Param("operator") String operator);
}
