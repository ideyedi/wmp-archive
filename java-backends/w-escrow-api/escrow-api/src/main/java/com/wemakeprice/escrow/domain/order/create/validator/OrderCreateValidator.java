package com.wemakeprice.escrow.domain.order.create.validator;

import com.wemakeprice.escrow.api.service.mart.MartProdValidationService;
import com.wemakeprice.escrow.api.service.order.production.OrderValidationLogic;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.production.request.validator.CartCouponValidator;
import com.wemakeprice.escrow.api.service.order.production.request.validator.CouponValidator;
import com.wemakeprice.escrow.api.service.order.production.request.validator.ReviewValidator;
import com.wemakeprice.escrow.api.service.order.realtime.RealTimeCheckManager;
import com.wemakeprice.escrow.domain.order.create.OrderCreateInputValidator;
import com.wemakeprice.escrow.domain.order.create.RefundAccountService;
import com.wemakeprice.order.create.validator.OrderRequestInputValidator;
import com.wemakeprice.order.create.validator.cashReceipt.CashReceiptValidationRequest;
import com.wemakeprice.order.create.validator.cashReceipt.CashReceiptValidator;
import com.wemakeprice.order.create.validator.product.ProductOptionStockValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class OrderCreateValidator {

    private final OrderCreateInputValidator orderCreateInputValidator;
    private final OrderRequestInputValidator orderRequestInputValidator;
    private final CashReceiptValidator cashReceiptValidator;
    private final MartProdValidationService martProdValidationService;
    private final OrderValidationLogic orderValidationLogic;
    private final ProductOptionStockValidator stockValidator;
    private final CouponValidator couponValidator;
    private final ShipFeeDiscountValidator shipFeeDiscountValidator;
    private final CartCouponValidator cartCouponValidator;
    private final OrderPriceValidator orderPriceValidator;
    private final PaymentPolicyValidator paymentPolicyValidator;
    private final RefundAccountService refundAccountService;
    private final RealTimeCheckManager realTimeCheckManager;
    private final ReviewValidator reviewValidator;
    private final ShippingAddressValidator shippingAddressValidator;

    /**
     * 주문생성에 필요한 Data 검증을 시작한다
     */
    public void validate(OrderRequest request) throws Exception {

        /* paymentOrder validation check */
        orderCreateInputValidator.validationPaymentOrder(request.getPaymentOrder());

        /* 입력값 Validation Check */
        orderRequestInputValidator.validate(request);

        /* 현금영수증 유효성 체크 */
        cashReceiptValidator.validate(CashReceiptValidationRequest.of(request.getPaymentOrder()));

        /* 마트상품 유효성 체크 */
        martProdValidationService.validateForOrder(request);

        /* basic validation check */
        orderValidationLogic.validationBasic(request);

        // 상품 재고 체크 및 재고업데이트
        stockValidator.validateAndInsert(request);
        /* 상품쿠폰, 즉시할인(제휴,상품) 유효성 체크 */
        couponValidator.validationCouponDiscount(request);

        /* 배송비즉시할인 유효성 체크 **/
        shipFeeDiscountValidator.validate(request);

        /* 장바구니 할인 유효성 체크 */
        cartCouponValidator.validationCartDiscount(request);

        /* 할인 정보 계산 */
        orderPriceValidator.validate(request);

        /* 결제수단 검증 */
        paymentPolicyValidator.validate(request);

        /* 환불계좌 검증 */
        refundAccountService.validateAndSave(request.getPaymentOrder());

        /* 실시간 재고체크, 실시간 가격체크 */
        realTimeCheckManager.stockCheck(request);

        /* 체험단 상품 유효성 체크 */
        reviewValidator.validate(request);

        /* 주문 배송지 유효성 체크 */
        shippingAddressValidator.validate(request);
    }
}
