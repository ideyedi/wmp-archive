package com.wemakeprice.escrow.api.service.cart;

import static com.wemakeprice.escrow.common.Constants.COUPON_NPU_RPU_ERROR_CODE_6602;
import static com.wemakeprice.escrow.common.Constants.COUPON_NPU_RPU_ERROR_CODE_6603;
import static com.wemakeprice.escrow.common.Constants.COUPON_NPU_RPU_ERROR_CODE_6604;
import static com.wemakeprice.escrow.common.Constants.COUPON_NPU_RPU_ERROR_CODE_6605;
import static com.wemakeprice.escrow.common.Constants.COUPON_NPU_RPU_SUCCESS_CODE;
import static com.wemakeprice.escrow.common.Constants.USER_TYPE_3;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50219;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50220;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50037;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50040;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50041;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50042;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50043;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50044;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50050;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50051;
import static com.wemakeprice.order.LogMarker.VALIDATION_FAIL;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.escrow.common.util.OrderUtils;
import com.wemakeprice.order.cart.validator.ProductTypeValidator;
import com.wemakeprice.order.discount.coupon.CouponServiceAdaptor;
import com.wemakeprice.order.product.MallType;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class PurchaseValidationService {

    private final CouponServiceAdaptor couponAdaptor;
    private final ProductTypeValidator productTypeValidator;


    /**
     * 장바구니/상품(딜)상세/재구매 구매하기 공통 Validation
     */
    public void commonPurchaseValidation(Prod prod, List<CartOptionSave> cartOptionSaveList, String dealYn, long cartNo, User user) {

        /* 제휴진입 구매제한 여부 체크 */
        this.affiLimitValidation(prod, dealYn);

        /* 판매유형(mallType) 구매제한 체크 */
        this.prodMallTypeValidation(prod, cartNo, user, dealYn);

        /* 상품유형(prodType) 구매제한 체크*/
        productTypeValidator.validate(prod, cartOptionSaveList, user);
    }

    /**
     * 제휴구매 제한 여부 확인
     */
    private void affiLimitValidation(Prod prod, String dealYn) {

        Long affiliateCd = OrderUtils.getWmpAffiliateCd();

        // 제휴 쿠키 존재 & 제휴진입 구매제한 상태 = 구매제한
        if (affiliateCd != null && "Y".equals(prod.getSale().getAffiPurchaseLimitYn())) {
            long prodNo = EscrowStringUtils.isNotEmpty(prod) ? prod.getBasic().getProdNo() : 0L;
            if (EscrowStringUtils.isNotEmpty(dealYn)) { // 딜(상품) 상세
                log.info(VALIDATION_FAIL, "제휴진입 구매제한 체크 - prodNo:{}, affiliateCd:{}", prodNo, affiliateCd);
                throw new CartValidationException(PROD_VALIDATION_50040, PROD_VALIDATION_50040.getMessage());
            } else { // 장바구니 -> 구매하기
                log.info(VALIDATION_FAIL, "제휴진입 구매제한 체크 - prodNo:{},  affiliateCd:{}", prodNo, affiliateCd);
                throw new CartValidationException(CART_PURCHASE_VALIDATION_50219, CART_PURCHASE_VALIDATION_50219.getMessage());
            }
        }
    }

    /**
     * 판매유형(mallType) Validation
     */
    private void prodMallTypeValidation(Prod prod, long cartNo, User user, String dealYn) {
        long mid = user.getMid();
        Basic basic = prod.getBasic();
        long prodNo = basic.getProdNo();
        String mallType = basic.getMallType();

        /*
         * 상품유형에 따른 분기처리
         */
        if (isNpuOrRpuOnly(mallType)) {
            /* NPU/RPU 전용상품 Validation */

            // 비회원 구매 불가
            if (mid <= 0) {
                log.info(VALIDATION_FAIL, "NPU/RPU 비회원 체크 - mid:{}", mid);
                throw new CartValidationException(PROD_VALIDATION_50037, PROD_VALIDATION_50037.getMessage(), basic.getProdNo());
            }
            // 사업자회원 구매불가
            if (USER_TYPE_3 == user.getUserType()) {
                throw new CartValidationException(PROD_VALIDATION_50051, PROD_VALIDATION_50051.getMessage(), prodNo);
            }

            String npuRpuPeriod = MallType.NPU.getCode().equals(mallType) ? "0" : basic.getUnPurchaseDay();

            // Coupon Service Call..
            String returnCode = couponAdaptor.validateUserBuyDate(mid, Integer.parseInt(npuRpuPeriod));
            log.info("getUserBuyDateCheck returnCode - {} ", returnCode);

            if (!COUPON_NPU_RPU_SUCCESS_CODE.equals(returnCode)) {
                if (COUPON_NPU_RPU_ERROR_CODE_6602.equals(returnCode)) {
                    // NPU 구매이력이 없는 고객님만 구매 가능한 경우
                    throw new CartValidationException(PROD_VALIDATION_50041, PROD_VALIDATION_50041.getMessage(), prodNo);
                } else if (COUPON_NPU_RPU_ERROR_CODE_6603.equals(returnCode)) {
                    // NPU 재가입 후 6개월 경과한 고객님만 구매 가능한경우
                    throw new CartValidationException(PROD_VALIDATION_50042, PROD_VALIDATION_50042.getMessage(), prodNo);
                } else if (COUPON_NPU_RPU_ERROR_CODE_6604.equals(returnCode)) {
                    // RPU 구매이력이 없는경우
                    throw new CartValidationException(PROD_VALIDATION_50043, PROD_VALIDATION_50043.getMessage(), prodNo);
                } else if (COUPON_NPU_RPU_ERROR_CODE_6605.equals(returnCode)) {
                    // RPU 기간내 구매이력이 있는경우
                    throw new CartValidationException(PROD_VALIDATION_50044, PROD_VALIDATION_50044.getMessage(), prodNo, new String[]{npuRpuPeriod});
                }
            }

        } else if (MallType.BIZ.getCode().equals(mallType)) {
            /* 비즈몰 전용상품 Validation */

            if (mid <= 0 || user.getUserType() != USER_TYPE_3) {
                if (EscrowStringUtils.isNotEmpty(dealYn)) { // 딜(상품) 상세
                    throw new CartValidationException(PROD_VALIDATION_50050, PROD_VALIDATION_50050.getMessage(), prodNo);
                } else { // 장바구니 -> 구매하기
                    throw new CartValidationException(CART_PURCHASE_VALIDATION_50220, CART_PURCHASE_VALIDATION_50220.getMessage(), prodNo);
                }
            }

        } else if (MallType.ICP.getCode().equals(mallType)) {
            /* 본인인증 상품 Validation */

            // 비회원/사업자회원 구매 불가
            if (mid <= 0) {
                log.info(VALIDATION_FAIL, "본인인증 상품 비회원 체크 - mid:{}", mid);
                throw new CartValidationException(PROD_VALIDATION_50037, PROD_VALIDATION_50037.getMessage(), prodNo);
            } else if (user.getUserType() == USER_TYPE_3) {
                log.info(VALIDATION_FAIL, "본인인증 상품 사업자회원 체크 -  mid:{}", mid);
                throw new CartValidationException(PROD_VALIDATION_50051, PROD_VALIDATION_50051.getMessage(), prodNo);
            }
        }
    }

    private boolean isNpuOrRpuOnly(String mallType) {
        return MallType.NPU.getCode().equals(mallType)
            || MallType.isRPUOnly(mallType);
    }
}
