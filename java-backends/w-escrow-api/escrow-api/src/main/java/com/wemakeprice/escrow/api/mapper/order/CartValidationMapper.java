package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.cart.PurchaseLimitDuration;
import org.apache.ibatis.annotations.Param;

/**
 * Created by we on 2017- 2- 14.
 */
@EscrowMasterConnection
public interface CartValidationMapper {


    /**
     * 구매수량제한체크
     * 제한설정 & 기간제한인경우 : N일동안 최대 N개 까지
     * 총 구매수량 > 상품 최대 구매수량
     * @param mid
     * @return
     */
    PurchaseLimitDuration selectOrderPurchaseLimitDurationPeriod(@Param("mid") long mid, @Param("prodNo") long prodNo, @Param("period") long period);

}
