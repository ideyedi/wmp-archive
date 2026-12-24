package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.AvailableCardPaymentMethod;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.AvailablePaymentMethod;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.AvailablePaymentMethodList;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Component
@RequiredArgsConstructor
public class AvailablePaymentMethodConverter {

    private final CardFreeInterestConverter cardFreeInterestConverter;

    public AvailablePaymentMethodList convert(List<PaymentMethod> paymentMethods, boolean canWPay) {
        AvailablePaymentMethodList list = new AvailablePaymentMethodList();

        paymentMethods.forEach(n -> {
            switch (n.getParentMethodCd()) {
                case "CARD":
                    list.getCardList().add(new AvailableCardPaymentMethod(n.getMethodNm(), n.getMethodCd(), cardFreeInterestConverter.convert(n.getWmpCardFree()), CardUtils.checkOverseaCard(n.getMethodCd())));
                    break;
                case "VBANK":
                    list.getVbankList().add(new AvailablePaymentMethod(n.getMethodNm(), n.getMethodCd()));
                    break;
                case "PHONE":
                    list.getPhoneList().add(new AvailablePaymentMethod(n.getMethodNm(), n.getMethodCd()));
                    break;
                case "RBANK":
                    list.setRbank(true);
                    break;
                case "EASY":
                    switch (n.getMethodCd()) {
                        case "WDPY":
                            // WPAY가 보여지도록 설정되었더라도 canWPay 가 true여야 함.
                            list.setWonderPay(canWPay && n.getParentDisplay().equals("Y"));
                            break;
                        case "NPAY":
                            list.setNaverPay(canWPay && n.getParentDisplay().equals("Y"));
                            break;
                        case "WKAO":
                            list.setKakaoPay(n.getParentDisplay().equals("Y"));
                            break;

                        default:
                            list.getEasyList().add(new AvailablePaymentMethod(n.getMethodNm(), n.getMethodCd()));
                            break;
                    }
                    break;
                default:
                    break;
            }
        });

        return list;
    }
}
