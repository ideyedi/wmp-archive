package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
import com.wemakeprice.escrow.api.mapper.order.PaymentSeedMapper;
import com.wemakeprice.escrow.api.service.order.product.DataProcessService;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.order.production.PurchaseUserSnapshot;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.common.dto.payment.PaymentStatus;
import com.wemakeprice.escrow.common.dto.pg.PgMobileSetAuth;
import com.wemakeprice.escrow.common.dto.pg.PgSetAuth;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.escrow.common.util.ProdAdditionUtils;
import com.wemakeprice.escrow.support.wmember.dto.Membership;
import com.wemakeprice.green.web.client.header.UserAgentType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Created by we on 2017- 11- 29.
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class OrderPaymentLogic {

    private final OrderCreateParamSet orderCreateParamSet;
    private final DataProcessService dataProcessService;
    private final PaymentSeedMapper paymentSeedMapper;

    /**
     * 1. payment_seed 최초생성
     */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void createPaymentSeed(OrderRequest request) {

        Purchase purchase = request.getPurchase();

        PaymentSeed paymentSeed = request.getPaymentSeed();
        paymentSeed.setPgAmount(purchase.getPgPaymentPrice());
        paymentSeed.setPointAmount(purchase.getPointPaymentPrice());

        paymentSeed.setPaymentStatus(PaymentStatus.F1);
        paymentSeed.setTotAmount(paymentSeed.getPgAmount() + paymentSeed.getPointAmount());
        paymentSeed.setRegId(String.valueOf(request.getMid()));
        paymentSeed.setChgId(String.valueOf(request.getMid()));
        dataProcessService.createPaymentSeed(paymentSeed);
    }

    /**
     * 2. 구매정보 생성
     */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void createPurchase(OrderRequest request) {
        dataProcessService.createPurchase(orderCreateParamSet.setPurchase(request));
    }

    /**
     * 3. 결제관련 정보 생성
     * // TODO: 2017- 11- 7 유료 무료 포인트값은 후처리시에 추가로 Update 한다.
     */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void createPayment(PaymentOrder paymentOrder, long paymentNo, long dbMid, List<Prod> prodListApi) {

        Payment payment = paymentOrder.getPayment();
        Purchase purchase = paymentOrder.getPurchase();

        //결제수단이 신용카드,실시간계좌이체,휴대폰,간편결제일경우 인증된 pgOid값을 가져온다.
        if (paymentOrder.getPayment().getParentMethodCd().equals(ParentMethodCd.CARD) || paymentOrder.getPayment().getParentMethodCd().equals(ParentMethodCd.RBANK)
                || paymentOrder.getPayment().getParentMethodCd().equals(ParentMethodCd.PHONE) || paymentOrder.getPayment().getParentMethodCd().equals(ParentMethodCd.EASY)) {

            if (paymentOrder.getUserAgentType() == UserAgentType.MWEB || paymentOrder.getUserAgentType() == UserAgentType.APP) {
                PgMobileSetAuth pgMobileSetAuth = paymentOrder.getPgMobileSetAuth();
                payment.setPgOid(pgMobileSetAuth.getPgOid());
            } else {
                PgSetAuth pgSetAuth = paymentOrder.getPgSetAuth();
                payment.setPgOid(pgSetAuth.getPgOid());
            }

        }
        /** Payment 문화비 소득공제여부 설정 */
        if (ProdAdditionUtils.isAllCultureProduct(prodListApi)) {
            paymentOrder.getPayment().setCultureCostYn("Y");
        } else {
            paymentOrder.getPayment().setCultureCostYn("N");
        }

        // 무통장 입금만료일시계산
        String vBankExpireDt = DateTimeUtils.parseDate(DateTimeUtils.addDays(DateTimeUtils.getCurrentDate(), 1), DateTimeUtils.SHORT_DATE);
        payment.setVbankExpireDt(payment.getParentMethodCd() == ParentMethodCd.VBANK ? vBankExpireDt + " 23:59:59" : null);
        payment.setMethodCd(payment.getParentMethodCd() == ParentMethodCd.RBANK ? ParentMethodCd.RBANK.getName() : payment.getMethodCd());

        orderCreateParamSet.setCashReceipt(payment, paymentOrder);
        orderCreateParamSet.setPayment(payment, paymentNo, purchase.getPgPaymentPrice(), dbMid);
        // Payment Table 정보생성
        paymentSeedMapper.createPayment(payment);
    }

    /**
     * 4. 주문 생성 시점 회원 정보 스냅샷. (회원 등급)
     */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void createPurchaseUserSnapshot(Purchase purchase, Membership membership) {
        PurchaseUserSnapshot purchaseUserSnapshot = new PurchaseUserSnapshot();
        purchaseUserSnapshot.setPurchaseNo(purchase.getPurchaseNo());
        purchaseUserSnapshot.setMid(purchase.getMid());
        purchaseUserSnapshot.setGrade(membership.getGrade().name());
        purchaseUserSnapshot.setInnerGrade(membership.getInnerGrade().name());

        dataProcessService.createPurchaseUserSnapshot(purchaseUserSnapshot);
    }
}
