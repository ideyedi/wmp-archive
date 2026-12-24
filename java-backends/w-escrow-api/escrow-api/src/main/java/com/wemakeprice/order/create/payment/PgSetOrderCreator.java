package com.wemakeprice.order.create.payment;

import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.verification.TotalOrderPrice;
import com.wemakeprice.escrow.common.dto.pg.PgSetOrder;
import org.springframework.stereotype.Component;

import static com.wemakeprice.escrow.common.Constants.N;
import static com.wemakeprice.escrow.common.Constants.ONE;
import static com.wemakeprice.escrow.common.Constants.Y;
import static com.wemakeprice.escrow.common.Constants.ZERO;

@Component
public class PgSetOrderCreator {
    /**
     * PG 인증 파라미터 생성
     *
     * @param paymentOrder
     * @return
     * @throws Exception
     */
    public PgSetOrder create(PaymentOrder paymentOrder, TotalOrderPrice totalOrderPrice) {
        PgSetOrder pgSetOrder = new PgSetOrder();

        pgSetOrder.setCartPathNo(paymentOrder.getCartPathSeed().getCartPathNo());
        pgSetOrder.setMid(paymentOrder.getPurchase().getMid());
        pgSetOrder.setPgKind(paymentOrder.getPayment().getPgKind());
        pgSetOrder.setPgMid(paymentOrder.getPayment().getPgMid());

        //상품명
        StringBuffer sbProdNm = new StringBuffer();
        sbProdNm.append(paymentOrder.getBundleList().get(ZERO).getOrderProdList().get(ZERO).getProdNm());
        if (paymentOrder.getBundleList().get(ZERO).getOrderProdList().size() > ONE) {
            sbProdNm.append(" 외 ");
            sbProdNm.append(paymentOrder.getBundleList().get(ZERO).getOrderProdList().size() - ONE);
            sbProdNm.append("건");
        }
        pgSetOrder.setProdNm(sbProdNm.toString());

//        pgSetOrder.setPgAmount(String.valueOf(paymentOrder.getPaymentSeed().getPgAmount()));
        pgSetOrder.setPgAmount(String.valueOf(totalOrderPrice.getCreatePgPrice()));

        //비회원 처리
        String purchaseName;
        String purchasePhone;
        String purchaseEmail;
        if (paymentOrder.getJoinNonuserParam() != null) {
            if (paymentOrder.getJoinNonuserParam().getUserStatus().equals(Y)) {
                purchaseName = paymentOrder.getJoinNonuserParam().getUserName();
                purchasePhone = paymentOrder.getJoinNonuserParam().getMobile();
                purchaseEmail = paymentOrder.getJoinNonuserParam().getEmail();
            } else {
                purchaseName = paymentOrder.getPaymentUser().getPurchaseName();
                purchasePhone = paymentOrder.getPaymentUser().getPurchasePhone();
                purchaseEmail = paymentOrder.getPaymentUser().getPurchaseEmail();
            }
        } else {
            purchaseName = paymentOrder.getPaymentUser().getPurchaseName();
            purchasePhone = paymentOrder.getPaymentUser().getPurchasePhone();
            purchaseEmail = paymentOrder.getPaymentUser().getPurchaseEmail();
        }

        pgSetOrder.setPurchaseName(purchaseName);
        pgSetOrder.setPurchasePhone(purchasePhone);
        pgSetOrder.setPurchaseEmail(purchaseEmail);

        pgSetOrder.setParentMethodCd(paymentOrder.getPayment().getParentMethodCd().getName());
        pgSetOrder.setMethodCd(paymentOrder.getPayment().getMethodCd());
        pgSetOrder.setCardQuota((String.valueOf(paymentOrder.getPayment().getCardQuota()).equals("1") ? "0" : String.valueOf(paymentOrder.getPayment().getCardQuota())));
        pgSetOrder.setVaReceipt(N);
        pgSetOrder.setVbankDate(paymentOrder.getPayment().getVbankExpireDt());

        return pgSetOrder;
    }
}
