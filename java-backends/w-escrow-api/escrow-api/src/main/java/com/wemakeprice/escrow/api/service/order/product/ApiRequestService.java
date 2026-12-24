package com.wemakeprice.escrow.api.service.order.product;

import com.wemakeprice.escrow.common.dto.order.JoinNonuserParam;
import com.wemakeprice.escrow.common.dto.payment.CommonSmsCertSuccessParam;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.verification.TotalOrderPrice;
import com.wemakeprice.escrow.common.dto.pg.PgReturn;
import com.wemakeprice.escrow.common.dto.stock.ProdStatusSetDto;
import com.wemakeprice.escrow.common.dto.user.User;

/**
 * Created by hoons on 2017. 7. 31..
 */
public interface ApiRequestService {


    User getUser(long mid);

    void callProdStock(ProdStatusSetDto prodStatus);

    PgReturn connectionPaymentServer(PaymentOrder paymentOrder, TotalOrderPrice totalOrderPrice);

    PgReturn connectionPaymentServerForMobile(PaymentOrder paymentOrder, TotalOrderPrice totalOrderPrice);

    long getNonmember(JoinNonuserParam joinNonuserParam);

    boolean pointCertification(CommonSmsCertSuccessParam commonSmsCertSuccessParam);
}
