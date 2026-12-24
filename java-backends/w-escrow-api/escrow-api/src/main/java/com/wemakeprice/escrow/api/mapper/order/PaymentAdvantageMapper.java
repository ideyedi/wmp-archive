package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.payment.PaymentAdvantage;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@EscrowMasterConnection
public interface PaymentAdvantageMapper {

    List<PaymentAdvantage> selectPaymentAdvantage(@Param("platform") String platform);

}