package com.wemakeprice.escrow.api.service.claim;

import com.wemakeprice.escrow.common.dto.claim.ClaimOrderCancelParam;
import com.wemakeprice.escrow.common.dto.claim.ClaimOrderCancelResponse;

/**
 * Created by we on 2017- 11- 14.
 */
public interface ClaimService {

    ClaimOrderCancelResponse orderStockCancel(ClaimOrderCancelParam claimOrderCancelParam) throws Exception;

}
