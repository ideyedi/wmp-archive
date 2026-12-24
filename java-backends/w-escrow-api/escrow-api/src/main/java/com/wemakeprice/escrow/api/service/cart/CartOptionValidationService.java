package com.wemakeprice.escrow.api.service.cart;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_OPTION_VALIDATION_50400;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_OPTION_VALIDATION_50401;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_OPTION_VALIDATION_50402;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50017;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50019;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.service.cart.PrdServiceHelper.DBType;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.CartSave;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Option;
import com.wemakeprice.escrow.common.dto.prod.OptionSel;
import com.wemakeprice.escrow.common.dto.prod.OptionSelValue;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Sale;
import com.wemakeprice.order.product.SaleStatus;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

/**
 * Created by we on 2017- 2- 14.
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class CartOptionValidationService {

    private final PrdService prdService;

    /**
     * 옵션 수정 관련 Validation
     */
    public void cartOptionValidation(CartSave cartSave) {
        // 대상상품정보를 조회한다.
        List<Prod> prodList = prdService.optionSelectV2(PrdServiceHelper.createProdOptionsFrom(cartSave), DBType.SLAVE, cartSave.getMid());
        if (CollectionUtils.isEmpty(prodList)) {
            throw new CartValidationException(PROD_VALIDATION_50017);
        }

        if (prodList.size() > 1) {
            log.warn("[cartSave option change] prodList size is " + prodList.size());
        }

        Prod prod = prodList.get(0);
        Basic basic = prod.getBasic();
        Sale sale = prod.getSale();

        // 1.장바구니 제한 여부='제한설정'
        if ("Y".equals(sale.getBasketLimitYn())) {
            throw new CartValidationException(CART_OPTION_VALIDATION_50400, CART_OPTION_VALIDATION_50400.getMessage(), basic.getProdNo());
        }
        cartSave.setCartLimitYn(sale.getBasketLimitYn());

        // 1.상품의 노출여부='비노출-상세접근불가'처리
        if ("N".equals(basic.getDispYn())) {
            throw new CartValidationException(CART_OPTION_VALIDATION_50401, CART_OPTION_VALIDATION_50401.getMessage(), basic.getProdNo(), new String[]{Long.toString(basic.getProdNo())});
        }
        // 3.상품상태='판매종료'
        if (SaleStatus.CLOSE.getCode().equals(basic.getSaleStatus())) {
            throw new CartValidationException(CART_OPTION_VALIDATION_50401, CART_OPTION_VALIDATION_50401.getMessage(), basic.getProdNo());
        }
        // 4.상품상태='판매중지', 5.상품의 판매상태='품절'
        if (SaleStatus.STOP.getCode().equals(basic.getSaleStatus())) {
            throw new CartValidationException(CART_OPTION_VALIDATION_50402, CART_OPTION_VALIDATION_50402.getMessage(), basic.getProdNo());
        }

        cartOptionValidation(prod, cartSave.getCartOptionSave());
    }

    /**
     * 옵션 관련 Validation
     */
    private void cartOptionValidation(Prod prod, List<CartOptionSave> cartOptionSaveList) {

        Option option = prod.getOption();
        OptionSel sel = option.getSel();
        long prodNo = prod.getBasic().getProdNo();
        for (CartOptionSave cartOptionSave : cartOptionSaveList) {

            /* 옵션일경우만 **/
            if ("Y".equals(sel.getOptUseYn())) {
                OptionSelValue optionSelValue = sel.getSelectedOption(cartOptionSave.getOptNo()).get();
                // 옵션노출여부
                cartOptionDispValidation(optionSelValue.getDispYn(), prodNo, optionSelValue.getOptNo());
                // 옵션판매상태
                cartOptionSaleStatusValidation(optionSelValue.getSaleStatus(), prodNo, optionSelValue.getOptNo());
            }

            /* 텍스트 옵션일경우 */
            if ("Y".equals(option.getTxt().getOptUseYn())) {
                cartOptionChangeTextTitleValidation(option, cartOptionSave, prod.getBasic().getProdNo());
            }
        }
    }

    /**
     * 옵션상품 노출여부='비노출'일경우
     */
    private void cartOptionDispValidation(String dispYn, long prodNo, long optNo) {
        // 2.옵션의 노출여부='비노출', //옵션노출여부
        if ("N".equals(dispYn)) {
            throw new CartValidationException(CART_OPTION_VALIDATION_50402, CART_OPTION_VALIDATION_50402.getMessage(), prodNo, optNo);
        }
    }

    /**
     * 옵션상품 판매상태='품절'일경우
     */
    private void cartOptionSaleStatusValidation(String saleStatus, long prodNo, long optNo) {
        // 6.옵션의 판매상태='품절', // 옵션판매상태
        if (!SaleStatus.SALE.getCode().equals(saleStatus)) {
            throw new CartValidationException(CART_OPTION_VALIDATION_50402, CART_OPTION_VALIDATION_50402.getMessage(), prodNo, optNo);
        }
    }

    /**
     * 텍스트 옵션 타이틀 변경된 경우 or 텍스트옵션 값이 널인 경우 or 텍스트옵션 단계가 변경된 경우
     */
    private void cartOptionChangeTextTitleValidation(Option option, CartOptionSave cartOptionSave, long prodNo) {
        if (option.getTxt().getOptDepth() != cartOptionSave.getDepth()) {   //텍스트옵션 단계가 변경된 경우
            throw new CartValidationException(PROD_VALIDATION_50019, PROD_VALIDATION_50019.getMessage(), prodNo, cartOptionSave.getOptNo());
        }

        if (option.getTxt().getOptDepth() == 1) {
            if (!option.getTxt().getOptTitle1().equals(cartOptionSave.getTopt1Title()) || ObjectUtils.isEmpty(cartOptionSave.getTopt1Val())) {
                throw new CartValidationException(PROD_VALIDATION_50019, PROD_VALIDATION_50019.getMessage(), prodNo, cartOptionSave.getOptNo());
            }
        } else if (option.getTxt().getOptDepth() == 2) {
            if (!option.getTxt().getOptTitle1().equals(cartOptionSave.getTopt1Title()) || ObjectUtils.isEmpty(cartOptionSave.getTopt1Val())) {
                throw new CartValidationException(PROD_VALIDATION_50019, PROD_VALIDATION_50019.getMessage(), prodNo, cartOptionSave.getOptNo());
            }
            if (!option.getTxt().getOptTitle2().equals(cartOptionSave.getTopt2Title()) || ObjectUtils.isEmpty(cartOptionSave.getTopt2Val())) {
                throw new CartValidationException(PROD_VALIDATION_50019, PROD_VALIDATION_50019.getMessage(), prodNo, cartOptionSave.getOptNo());
            }
        }
    }
}
