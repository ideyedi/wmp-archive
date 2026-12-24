package com.wemakeprice.escrow.api.service.claim.impl;

import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.mapper.order.ClaimMapper;
import com.wemakeprice.escrow.api.mapper.order.ClaimSlaveMapper;
import com.wemakeprice.escrow.api.service.claim.ClaimService;
import com.wemakeprice.escrow.api.service.stock.StockServiceManager;
import com.wemakeprice.escrow.common.dto.claim.ClaimOrderCancelParam;
import com.wemakeprice.escrow.common.dto.claim.ClaimOrderCancelResponse;
import com.wemakeprice.escrow.common.dto.claim.ClaimOrderCancelStatus;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.wemakeprice.escrow.common.Constants.SHIP_STATUS_D1;
import static com.wemakeprice.escrow.common.Constants.SHIP_STATUS_D2;
import static com.wemakeprice.escrow.common.Constants.SHIP_STATUS_D4;
import static com.wemakeprice.escrow.common.Constants.SHIP_STATUS_N1;
import static com.wemakeprice.escrow.common.Constants.SHIP_STATUS_N2;
import static com.wemakeprice.escrow.common.Constants.SHIP_STATUS_NN;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_E;

/**
 * Created by we on 2017- 11- 14.
 */
@Service("ClaimService")
@Slf4j
@AllArgsConstructor
public class ClaimServiceImpl implements ClaimService {

    private ClaimMapper claimMapper;
    private ClaimSlaveMapper claimSlaveMapper;
    private StockServiceManager stockServiceManager;

    /**
     * 클레임에서 주문취소시 재고를 환원해 준다.
     *
     * @param claimOrderCancelParam
     */
    @Override
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public ClaimOrderCancelResponse orderStockCancel(ClaimOrderCancelParam claimOrderCancelParam) {

        log.info("[클레임주문취소] Param - {}", claimOrderCancelParam);
        if (claimOrderCancelParam.getCancelQty() <= 0 || EscrowStringUtils.isEmpty(claimOrderCancelParam) || claimOrderCancelParam.getMid() <= 0) {
            throw new InvalidRequestParameterException(EscrowApiResult.CLAIM_ORDER_CANCEL_8000, "재고취소시 요청한 Param값이 불충분합니다.");
        }
        //주문취소 결제상태 확인(F2,F3)만 가능합니다.
        ClaimOrderCancelStatus claimOrderPaymentStatus = claimMapper.selectOrderCancelPaymentStatus(claimOrderCancelParam.getPurchaseNo(), claimOrderCancelParam.getMid());

        //주문취소 배송상태 확인 default:[NN,D1,D2,N1,N2]만 가능합니다. 예외상품 E-ticket 배송상태 D4도 가능
        List<String> cancelableShipStatusList = new ArrayList<>(Arrays.asList(
                SHIP_STATUS_NN, SHIP_STATUS_D1, SHIP_STATUS_D2, SHIP_STATUS_N1, SHIP_STATUS_N2
        ));
        //취소 대상 상품타입 조회
        claimOrderCancelParam.setProdType(claimSlaveMapper.selectSlaveOrderCancelProdType(claimOrderCancelParam.getBundleNo(), claimOrderCancelParam.getProdNo()));

        if (ORDER_PROD_PROD_TYPE_E.equals(claimOrderCancelParam.getProdType())) { // E-ticket 배송상태 D4추가
            cancelableShipStatusList.add(SHIP_STATUS_D4);
        }
        ClaimOrderCancelStatus claimOrderShipStatus = claimMapper.selectOrderCancelShipStatus(claimOrderCancelParam.getBundleNo(), claimOrderCancelParam.getMid(), cancelableShipStatusList);

        if (EscrowStringUtils.isEmpty(claimOrderPaymentStatus) || EscrowStringUtils.isEmpty(claimOrderShipStatus)) {
            throw new InvalidRequestParameterException(EscrowApiResult.CLAIM_ORDER_CANCEL_8001, "결제상태 혹은 배송상태가 주문 취소가 불가능한 상태입니다.");
        }

        stockServiceManager.claimRestore(claimOrderCancelParam);

        return ClaimOrderCancelResponse.success();
    }
}
