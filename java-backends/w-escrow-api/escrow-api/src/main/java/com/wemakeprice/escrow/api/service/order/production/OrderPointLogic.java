package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.product.DataProcessService;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wmp.point.adapter.CancelTransactionData;
import com.wmp.point.adapter.PointAdapterException;
import com.wmp.point.adapter.UseTransactionData;
import com.wmp.point.adapter.support.WdsPointAdapter;
import com.wmp.point.adapter.support.WdsPointAdapterImpl;
import com.wmp.point.dto.CancelPointDTO;
import com.wmp.point.dto.UsePointDTO;
import com.wmp.point.dto.request.CancelPointOptions;
import com.wmp.point.dto.request.CancelPointParams;
import com.wmp.point.dto.request.UsePointOptions;
import com.wmp.point.dto.request.UsePointParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import static com.wemakeprice.escrow.common.Constants.POINT_ADAPTER_CANCEL;
import static com.wemakeprice.escrow.common.Constants.POINT_ADAPTER_USE;
import static com.wemakeprice.escrow.common.Constants.WDS;

/**
 * Created by we on 2017- 11- 29.
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class OrderPointLogic {

    private final DataProcessService dataProcessService;

    /**
     * 5. 포인트 사용
     */
    public UseTransactionData usePointProcess(long mid, long usePoint, long purchaseNo) throws Exception {

        if (usePoint < 1L) {
            return null;
        }

        UseTransactionData useTransactionData;
        WdsPointAdapter pointAdapter = new WdsPointAdapterImpl(WDS);
        try {
            UsePointParams usePointParams = new UsePointParams();
            usePointParams.setUserId(String.valueOf(mid));
            usePointParams.setServiceTrxId(this.getPointAdaptorServiceTrxId(purchaseNo));
            usePointParams.setPointValue(String.valueOf(usePoint));

            UsePointOptions usePointOptions = new UsePointOptions();
            usePointOptions.setCustomerView(POINT_ADAPTER_USE);

            useTransactionData = pointAdapter.usePoint(usePointParams, usePointOptions);

        } catch (PointAdapterException e) {
            log.warn("usePoint Error:", e);
            throw InvalidRequestParameterException.create(EscrowApiResult.POINT_CERTIFICATION_FAIL);
        }

        return useTransactionData;
    }

    /**
     * 5-2. 포인트 커밋처리
     */
    public UsePointDTO userPointCommit(UseTransactionData useTransactionData) throws Exception {

        UsePointDTO usePointDTO;
        WdsPointAdapter pointAdapter = new WdsPointAdapterImpl(WDS);
        try {
            usePointDTO = pointAdapter.commitUsePoint(useTransactionData);

        } catch (PointAdapterException e) {
            log.warn("userPointCommit Error:", e);
            pointAdapter.rollback(useTransactionData);
            throw InvalidRequestParameterException.create(EscrowApiResult.POINT_CERTIFICATION_FAIL);

        } catch (Exception e) {
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5033);
        }

        return usePointDTO;
    }

    /**
     * 5-3. 포인트 rollback 혹은 취소처리
     */
    public CancelPointDTO userPointCancel(PaymentOrder paymentOrder) {
        CancelPointDTO cancelPointDTO = null;
        try {
            // 포인트 사용하지 않은 경우
            if (paymentOrder.getUseTransactionData() == null) {
                return null;
            }

            WdsPointAdapter pointAdapter = new WdsPointAdapterImpl(WDS);
            // 포인트 사용요청만 한 경우 RollBack처리
            if (paymentOrder.getUsePointDTO() == null) {
                pointAdapter.rollback(paymentOrder.getUseTransactionData());

            } else { // 포인트 사용정보가 있을경우 취소처리
                CancelPointParams cancelPointParams = new CancelPointParams();
                cancelPointParams.setUserId(String.valueOf(paymentOrder.getPurchase().getMid()));
                cancelPointParams.setServiceTrxId(this.getPointAdaptorServiceTrxId(paymentOrder.getPurchase().getPurchaseNo()));
                cancelPointParams.setPointValue(String.valueOf(paymentOrder.getPaymentSeed().getPointAmount()));

                CancelPointOptions cancelPointOptions = new CancelPointOptions();
                cancelPointOptions.setCustomerView(POINT_ADAPTER_CANCEL);

                CancelTransactionData transactionData = pointAdapter.cancelPoint(cancelPointParams, cancelPointOptions);
                cancelPointDTO = pointAdapter.commitCancelPoint(transactionData);

                if (cancelPointDTO != null && StringUtils.hasText(cancelPointDTO.getCancelPrice())) {
                    PaymentSeed paymentSeed = paymentOrder.getPaymentSeed();
                    paymentSeed.setCancelPointAmount(Long.parseLong(cancelPointDTO.getCancelPrice()));
                    dataProcessService.updatePaymentSeedCancelPointAmt(paymentSeed);
                }
            }

        } catch (Exception e) {
            log.info("포인트 사용취소 오류", e);
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5034);
        }

        return cancelPointDTO;
    }

    private String getPointAdaptorServiceTrxId(long purchaseNo) {
        return WDS + "_" + purchaseNo;
    }
}
