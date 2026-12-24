package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.escrow.api.service.order.OrderPolicyService;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyApplyMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyMethodResponse;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.adaptor.v1.ordersheet.app.AppInfo;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.OrderSheetPaymentRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import static com.wemakeprice.escrow.common.Constants.N;
import static com.wemakeprice.escrow.common.Constants.Y;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Service
@RequiredArgsConstructor
public class OrderSheetPaymentPolicyFinder {
    private final OrderPolicyService orderPolicyService;

    /**
     * 우선순위 가장 높은 결제정책 리턴 (결제정책을 들고 다니기 위함)
     *
     * @return
     */
    public PaymentPolicyApplyMethod findPaymentPolicyApplyMethod(
            OrderSheetPaymentRequest request,
            boolean exceptWonder,
            boolean iosAppInReview) {

        //장바구니에서 넘어온 상품, 카테고리를 담는다
        AppInfo appInfo = request.getAppInfo();
        PaymentPolicyMethodResponse paymentPolicyMethodResponse = new PaymentPolicyMethodResponse();
        paymentPolicyMethodResponse.setChannelId(appInfo.getChannelId());
        paymentPolicyMethodResponse.setExistsIos(iosAppInReview ? Y : N);
        paymentPolicyMethodResponse.setExistsWonder(exceptWonder ? Y : N);
        paymentPolicyMethodResponse.setExceptVBankYn(request.isContainNpuRpu() ? Y : N);
        paymentPolicyMethodResponse.setPlatform(appInfo.getUserAgentType() == UserAgentType.PC ? "PC" : "모바일");

        paymentPolicyMethodResponse.setProdNoList(request.getProdNoList());
        paymentPolicyMethodResponse.setLcateList(request.getLcateList());
        paymentPolicyMethodResponse.setMcateList(request.getMcateList());
        paymentPolicyMethodResponse.setScateList(request.getScateList());
        paymentPolicyMethodResponse.setDcateList(request.getDcateList());
        paymentPolicyMethodResponse.setChannelId(request.getChannelId());

        //우선 순위가 높은 결제 정책을 1개 리턴한다
        return orderPolicyService.selectPaymentPolicyApplyMethodList(paymentPolicyMethodResponse);
    }
}