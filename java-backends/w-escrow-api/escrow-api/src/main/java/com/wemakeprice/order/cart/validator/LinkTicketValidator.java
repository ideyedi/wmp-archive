package com.wemakeprice.order.cart.validator;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.service.order.production.OrderTicketLogic;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.order.TicketIssue;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Etc;
import com.wemakeprice.escrow.common.dto.prod.Option;
import com.wemakeprice.escrow.common.dto.prod.OptionSel;
import com.wemakeprice.escrow.common.dto.prod.OptionSelValue;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.wemakeprice.escrow.common.Constants.PROD_OPT_USE_Y;
import static com.wemakeprice.escrow.common.Constants.Y;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50047;
import static com.wemakeprice.order.LogMarker.VALIDATION_FAIL;

@Component
@AllArgsConstructor
@Slf4j
public class LinkTicketValidator {

    private OrderTicketLogic orderTicketLogic;

    public void validate(Prod prod, List<CartOptionSave> cartOptionSaveList, Long mid) {
        Etc etc = prod.getEtc();
        Basic basic = prod.getBasic();
        Option option = prod.getOption();
        OptionSel sel = option.getSel();

        // 5. 상품업체상품코드/옵션업체상품코드 체크
        for (CartOptionSave cartOptionSave : cartOptionSaveList) {
            /** 선택형 옵션 상품인경우, **/
            if (sel.getOptUseYn().equals(PROD_OPT_USE_Y)) {
                OptionSelValue optionSelValue = sel.getSelectedOption(cartOptionSave.getOptNo()).get();
                if (EscrowStringUtils.isEmpty(optionSelValue.getSellerOptCd())) {
                    // 업체옵션코드 없는경우, Exception
                    log.error(VALIDATION_FAIL, "비배송상품 옵션 업체상품코드 오류 -  prodType:{}, prodNo:{}", basic.getProdType(), basic.getProdNo());
                    throw new CartValidationException(PROD_VALIDATION_50047, PROD_VALIDATION_50047.getMessage(), basic.getProdNo());
                }
            } else {
                // 일반상품/텍스트상품 업체상품코드 체크
                if (EscrowStringUtils.isEmpty(etc.getSellerProdCd())) {
                    // 업체상품코드 없는경우 Exception
                    log.error(VALIDATION_FAIL, "비배송상품 업체상품코드 오류 - prodType:{}, prodNo:{}", basic.getProdType(), basic.getProdNo());
                    throw new CartValidationException(PROD_VALIDATION_50047, PROD_VALIDATION_50047.getMessage(), basic.getProdNo());
                }
            }
        }

        // 6. 티켓발급처 체크 (백엔드개발팀 제공쿼리 사용)
        TicketIssue ticketIssue = orderTicketLogic.getTicketPartnerInfo(basic.getPartnerId());
        if (EscrowStringUtils.isNotEmpty(ticketIssue)) {
            if (Y.equals(ticketIssue.getIsOrder()) && Y.equals(ticketIssue.getIsIssue())) {
                // 정상 주문성공
                log.info("[mid_{}][E_TICKET_ISSUE] 비배송상품 발급 성공 - [prodType:{}, prodNo:{}, ticketIssue:{}}]", mid, basic.getProdType(), basic.getProdNo(), ticketIssue);
            } else {
                log.warn("[mid_{}][PROD_VALIDATION_50047] 비배송상품 티켓발급처 오류 - [prodType:{}, prodNo:{}, ticketIssue:{}}]", mid, basic.getProdType(), basic.getProdNo(), ticketIssue);
                throw new CartValidationException(PROD_VALIDATION_50047, PROD_VALIDATION_50047.getMessage(), basic.getProdNo());
            }
        } else {
            // 해당 파트너업체 정보 없을경우 Exception
            log.warn("[mid_{}][PROD_VALIDATION_50047] 비배송상품 티켓발급처 오류 - [prodType:{}, prodNo:{}, ticketIssue:null]", mid, basic.getProdType(), basic.getProdNo());
            throw new CartValidationException(PROD_VALIDATION_50047, PROD_VALIDATION_50047.getMessage(), basic.getProdNo());
        }
    }
}
