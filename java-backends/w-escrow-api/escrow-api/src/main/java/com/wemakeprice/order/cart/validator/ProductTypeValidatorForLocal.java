package com.wemakeprice.order.cart.validator;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Ticket;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.List;

import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TICKET_LINK_TYPE_DIRECT;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TICKET_LINK_TYPE_EXTERNAL;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TICKET_LINK_TYPE_INTERNAL;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TICKET_LINK_TYPE_PARTNER;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TICKET_VALID_PERIOD_DATE;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TICKET_VALID_PERIOD_PERIOD;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TRANS_TYPE_D;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50047;
import static com.wemakeprice.order.LogMarker.VALIDATION_FAIL;


@Slf4j
@Component
@AllArgsConstructor
public class ProductTypeValidatorForLocal {
    private LinkTicketValidator linkTicketValidator;

    public void validate(Prod prod, List<CartOptionSave> cartOptionSaveList, Long mid) {
        Ticket ticket = prod.getTicket();
        Basic basic = prod.getBasic();

        /* 공통 유효성 체크 */
        // 1. 거래유형 직매입 구매제한
        if (ORDER_PROD_TRANS_TYPE_D.equals(basic.getTransType())) {
            log.error(VALIDATION_FAIL, "비배송상품 직매입 구매제한 - prodType:{}, prodNo:{}", basic.getProdType(), basic.getProdNo());
            throw new CartValidationException(PROD_VALIDATION_50047, PROD_VALIDATION_50047.getMessage(), basic.getProdNo());
        }
        // 2. 티켓정보, 티켓연동유형 empty 체크
        if (ObjectUtils.isEmpty(ticket) || StringUtils.isEmpty(ticket.getLinkType())) {
            log.error(VALIDATION_FAIL, "비배송상품 티켓정보 Empty - prodType:{}, prodNo:{}, ticket:{}", basic.getProdType(), basic.getProdNo(), ticket);
            throw new CartValidationException(PROD_VALIDATION_50047, PROD_VALIDATION_50047.getMessage(), basic.getProdNo());
        }

        // 3-1. 티켓유형 직접연동 제한
        if (ticket.getLinkType().equals(ORDER_PROD_TICKET_LINK_TYPE_DIRECT)) {
            log.error(VALIDATION_FAIL, "지역상품 직접연동 유형 구매제한 - prodNo:{}", prod.getProdNo());
            throw new CartValidationException(PROD_VALIDATION_50047, PROD_VALIDATION_50047.getMessage(), prod.getProdNo());
        }
        // 3-2. 티켓유형(내부/외부)에 따른 유효성 체크
        if (ticket.getLinkType().equals(ORDER_PROD_TICKET_LINK_TYPE_INTERNAL) || ticket.getLinkType().equals(ORDER_PROD_TICKET_LINK_TYPE_PARTNER)) {
            // 3-2-1. 티켓유효기간(기간/발급일) 구분값 empty 체크
            if (StringUtils.isEmpty(ticket.getValidPeriod())) {
                log.error(VALIDATION_FAIL, "지역상품 티켓유효기간 구분값 empty - prodNo:{}, ticket:{}", prod.getProdNo(), ticket);
                throw new CartValidationException(PROD_VALIDATION_50047, PROD_VALIDATION_50047.getMessage(), prod.getProdNo());
            }
            // 3-2-2. 티켓유효기간에 따른 유효성 체크 -> '기간'이면 시작일과 종료일 empty 체크
            if (ticket.getValidPeriod().equals(ORDER_PROD_TICKET_VALID_PERIOD_PERIOD) && (StringUtils.isEmpty(ticket.getValidStartDt()) || StringUtils.isEmpty(ticket.getValidEndDt()))) {
                log.error(VALIDATION_FAIL, "지역상품 PERIOD 유효기간 empty - prodNo:{}, ticket:{}", prod.getProdNo(), ticket);
                throw new CartValidationException(PROD_VALIDATION_50047, PROD_VALIDATION_50047.getMessage(), prod.getProdNo());
            }
            // 3-2-3. 티켓유효기간에 따른 유효성 체크 -> '구매일'이면 발급일 empty 체크
            if (ticket.getValidPeriod().equals(ORDER_PROD_TICKET_VALID_PERIOD_DATE) && StringUtils.isEmpty(ticket.getValidDay())) {
                log.error(VALIDATION_FAIL, "지역상품 DATE 구매일 empty - prodNo:{}, ticket:{}", prod.getProdNo(), ticket);
                throw new CartValidationException(PROD_VALIDATION_50047, PROD_VALIDATION_50047.getMessage(), prod.getProdNo());
            }
        }
        // 3-4. 티켓유형(외부연동)에 따른 유효성 체크 -> 상품업체코드/옵션업체코드/티켓발급처
        if (ticket.getLinkType().equals(ORDER_PROD_TICKET_LINK_TYPE_EXTERNAL)) {
            linkTicketValidator.validate(prod, cartOptionSaveList, mid);
        }
    }
}
