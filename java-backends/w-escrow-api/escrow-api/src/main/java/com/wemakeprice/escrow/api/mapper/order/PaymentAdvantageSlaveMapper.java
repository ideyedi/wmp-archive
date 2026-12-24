package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowSlaveConnection;
import com.wemakeprice.escrow.common.dto.payment.PaymentAdvantage;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@EscrowSlaveConnection
public interface PaymentAdvantageSlaveMapper {

    List<PaymentAdvantage> selectSlavePaymentAdvantage(@Param("platform") String platform);

    List<String> selectSlavePaymentAdvantageDetailInfo(@Param("platform") String platform);


}