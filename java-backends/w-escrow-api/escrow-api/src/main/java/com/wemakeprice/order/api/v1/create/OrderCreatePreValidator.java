package com.wemakeprice.order.api.v1.create;

import com.wemakeprice.escrow.api.service.mart.MartProdValidationService;
import com.wemakeprice.escrow.api.service.order.production.OrderValidationLogic;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequestAggregator;
import com.wemakeprice.escrow.api.service.order.production.request.validator.CartCouponValidator;
import com.wemakeprice.escrow.api.service.order.production.request.validator.CouponValidator;
import com.wemakeprice.escrow.api.service.wstyle.WStyleProdValidator;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.order.create.validator.OrderRequestInputValidator;
import com.wemakeprice.order.create.validator.cashReceipt.CashReceiptValidationRequest;
import com.wemakeprice.order.create.validator.cashReceipt.CashReceiptValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class OrderCreatePreValidator {
    private final OrderRequestAggregator orderRequestAggregator;
    private final CouponValidator couponValidator;
    private final CartCouponValidator cartCouponValidator;
    private final MartProdValidationService martProdValidationService;
    private final OrderRequestInputValidator orderRequestInputValidator;
    private final OrderValidationLogic orderValidationLogic;
    private final WStyleProdValidator wStyleProdValidator;
    private final CashReceiptValidator cashReceiptValidator;

    public void validate(PaymentOrder paymentOrder, Long mid) throws Exception {

        OrderRequest request = orderRequestAggregator.createForValidation(mid, paymentOrder);

        /* 입력값 Validation Check */
        orderRequestInputValidator.validate(request);

        /* 현금영수증 유효성 체크 */
        cashReceiptValidator.validate(CashReceiptValidationRequest.of(request.getPaymentOrder()));

        /* 마트상품 유효성 체크 */
        martProdValidationService.validateForOrder(request);

        /* basic validation check */
        orderValidationLogic.validationBasic(request);

        /* 상품쿠폰, 즉시할인(제휴,상품) 유효성 체크 */
        couponValidator.validationCouponDiscount(request);

        /* 장바구니 할인 유효성 체크 */
        cartCouponValidator.validationCartDiscount(request);

        /* WStyle앱의 상품 유효성 체크 */
        wStyleProdValidator.validateForOrder(request);
    }
}
