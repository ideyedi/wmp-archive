package com.wemakeprice.order.cart.validator.product.option;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.prod.OptionTxt;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.util.OrderUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.Range;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import static com.wemakeprice.escrow.common.Constants.ENG;
import static com.wemakeprice.escrow.common.Constants.KOR;
import static com.wemakeprice.escrow.common.Constants.NUM;
import static com.wemakeprice.escrow.common.Constants.PROD_TXT_DEPTH_2;
import static com.wemakeprice.escrow.common.Constants.SPC_3;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50019;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50034;

/**
 * 텍스트 옵션일경우
 **/
@Slf4j
@Component
public class TextOptionValidator {
    private static final Range<Integer> OPTION_DEPTH_RANGE = Range.between(1, 2);

    public void validate(Prod prod, CartOptionSave cartOptionSave) {
        OptionTxt textOption = prod.getOption().getTxt();
        if (Constants.isFalse(textOption.getOptUseYn())) {
            return;
        }

        if (!OPTION_DEPTH_RANGE.contains(textOption.getOptDepth())) {
            log.error("invalid text option depth ... productNo={}, textOption={}", prod.getProdNo(), textOption);
            throw new CartValidationException(PROD_VALIDATION_50019);
        }

        /** 텍스트옵션 단계 저장 OPT_DEPTH_171212 **/
        cartOptionSave.setDepth(textOption.getOptDepth());

        if (!textOption.getOptTitle1().equals(cartOptionSave.getTopt1Title())) {
            throw new CartValidationException(PROD_VALIDATION_50019, PROD_VALIDATION_50019.getMessage(), prod.getProdNo(), cartOptionSave.getOptNo());
        }

        checkOptionValue(cartOptionSave.getTopt1Val(), prod.getProdNo(), cartOptionSave.getOptNo());

        if (textOption.getOptDepth() == PROD_TXT_DEPTH_2) {
            if (!textOption.getOptTitle2().equals(cartOptionSave.getTopt2Title())) {
                throw new CartValidationException(PROD_VALIDATION_50019, PROD_VALIDATION_50019.getMessage(), prod.getProdNo(), cartOptionSave.getOptNo());
            }

            checkOptionValue(cartOptionSave.getTopt2Val(), prod.getProdNo(), cartOptionSave.getOptNo());
        }
    }

    private void checkOptionValue(String optionValue, long productNo, long optionNo) {
        if (StringUtils.isEmpty(optionValue)) {
            throw new CartValidationException(PROD_VALIDATION_50019, PROD_VALIDATION_50019.getMessage(), productNo, optionNo);
        }

        if (!OrderUtils.isPattern(optionValue, KOR, ENG, NUM, SPC_3)) {
            throw new CartValidationException(PROD_VALIDATION_50034, PROD_VALIDATION_50034.getMessage(), productNo, optionNo);
        }
    }
}
