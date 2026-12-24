package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.production.validator.CartPathSeedValidator;
import com.wemakeprice.escrow.api.service.order.production.validator.CreateBundleValidator;
import com.wemakeprice.escrow.api.service.order.production.validator.CreateOrderProdValidator;
import com.wemakeprice.escrow.api.service.order.production.validator.CreatePurchaseProdTypeValidator;
import com.wemakeprice.escrow.api.service.order.production.validator.CreateUserValidator;
import com.wemakeprice.escrow.api.service.order.production.validator.PointCertificationValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Created by we on 2017- 11- 29.
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class OrderValidationLogic {

    private final CartPathSeedValidator cartPathSeedValidator;
    private final CreateBundleValidator createBundleValidator;
    private final CreatePurchaseProdTypeValidator createPurchaseProdTypeValidator;
    private final CreateOrderProdValidator createOrderProdValidator;
    private final CreateUserValidator createUserValidator;
    private final PointCertificationValidator pointCertificationValidator;

    /**
     * 2. 주문생성시 Data를 검증한다.
     *
     * @throws Exception
     */
    public void validationBasic(OrderRequest orderRequest) throws Exception {

        /** 주문가능상품 존재유무 검증 **/
        cartPathSeedValidator.validate(orderRequest);

        /** 묶음배송 검증**/
        createBundleValidator.validate(orderRequest);

        /** 구매상품타입 기준 상품검증 (주문단위 검증) */
        createPurchaseProdTypeValidator.validate(orderRequest);

        /** 상품검증, 옵션검증, 재고수량 검증 (상품단위 검증) **/
        createOrderProdValidator.validate(orderRequest);

        /** user 정보 검증**/
        /** 본인인증 검증 **/
        createUserValidator.validate(orderRequest);

        /** 포인트 사용 인증 **/
        pointCertificationValidator.validate(orderRequest);
    }
}
