package com.wemakeprice.order.create.validator.product;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.prod.Option;
import com.wemakeprice.escrow.common.dto.prod.OptionSelValue;
import com.wemakeprice.escrow.common.dto.prod.OptionTxt;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.order.product.SelectedOption;
import com.wemakeprice.order.product.TransType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.util.Objects;

@Slf4j
@Component
public class ProductOptionValidatorForCreate {
    /**
     * 1.옵션별 재고수량체크
     * 2.옵션별 판매상태체크
     * 3.옵션별 노출여부체크
     * 4.옵션별 텍스트타이틀 변경여부체크
     */
    public void validate(OrderProd orderProd, Prod resultProd) {

        for (OrderOpt orderOpt : orderProd.getOrderOpt()) {
            validateOrderOpt(orderOpt, resultProd);
        }
    }

    private void validateOrderOpt(OrderOpt orderOpt, Prod resultProd) {
        Option option = resultProd.getOption();

        // textoption
        if (option.isTextOption()) {
            this.checkTextOption(option.getTxt(), orderOpt);
        }

        SelectedOption selectedOption = option.getSel().getSelectedOption(orderOpt.getOptNo());
        if (selectedOption.isEmpty()) {
            log.info(" - 판매되지 않는 상품 포함 [productNo: {}, optionNo:{}]", resultProd.getProdNo(), orderOpt.getOptNo());
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5102);
        }


        /** 옵션판매상태 확인 **/
        if (!selectedOption.isSale()) {
            log.info("[NOT_SALE] - [option:{}]", selectedOption.get());
            throw InvalidRequestParameterException.create(EscrowApiResult.NOT_SALE);
        }

        /** 옵션노출여부 확인 **/
        if (!selectedOption.isDisplay()) {
            log.info("[ORDER_CREATE_ERROR_5102] - option:{}", selectedOption.get());
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5102);
        }

        if (TransType.DIRECT == resultProd.getTransType() && CollectionUtils.isEmpty(selectedOption.get().getItemList())) {
            log.info("[ORDER_CREATE_ERROR_5072] - option:{}", selectedOption.get());
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5072);
        }

        if (option.getSel().isOptUse()) {
            OptionSelValue optionSelValue = selectedOption.get();
            if (orderOpt.getOptPrice() != optionSelValue.getOptPrice()) {
                log.info("[NOT_SALE_PRICE] - 옵션금액 변경 [ORG_OPT_NO:{}, ORG_OPT_PRICE:{}, OPT_NO:{}, OPT_PRICE:{}]", orderOpt.getOptNo(), orderOpt.getOptPrice(), selectedOption.get().getOptNo(), selectedOption.get().getOptPrice());
                throw InvalidRequestParameterException.create(EscrowApiResult.NOT_SALE_PRICE);
            }

            if (optionSelValue.getOptSalePrice() < 0 || (resultProd.getSalePrice() + optionSelValue.getOptPrice()) < 0) {
                log.info("[NOT_SALE_PRICE] - 옵션가 마이너스 금액 옵션적용가[{}] 상품가[{}] 옵션가[{}]", optionSelValue.getOptSalePrice(), resultProd.getSalePrice(), optionSelValue.getOptPrice());
                throw InvalidRequestParameterException.create(EscrowApiResult.NOT_SALE_PRICE);
            }

            if (optionSelValue.getOptSalePrice() != (resultProd.getSalePrice() + optionSelValue.getOptPrice())) {
                log.info("[NOT_SALE_PRICE] - 옵션가 금액 상이  옵션적용가[{}] 상품가[{}] 옵션가[{}]", optionSelValue.getOptSalePrice(), resultProd.getSalePrice(), optionSelValue.getOptPrice());
                throw InvalidRequestParameterException.create(EscrowApiResult.NOT_SALE_PRICE);
            }
        }
    }

    /**
     * 텍스트옵션 변경여부 체크
     */
    private void checkTextOption(OptionTxt optionTxt, OrderOpt orderOpt) {
        String orgTitle1 = optionTxt.getOptTitle1();
        String orgTitle2 = optionTxt.getOptTitle2();
        String title1 = orderOpt.getTopt1Title();
        String title2 = orderOpt.getTopt2Title();
        if (orgTitle1 != null && !Objects.equals(orgTitle1, title1) ||
                (orgTitle2 != null && !Objects.equals(orgTitle2, title2))) {
            log.info("[DIFFERENT_OPT] - [orgTitle:{}-{}, title:{}-{}]", orgTitle1, orgTitle2, title1, title2);
            throw InvalidRequestParameterException.create(EscrowApiResult.DIFFERENT_OPT);
        }

        int txtOptDepth = 0;
        if (!ObjectUtils.isEmpty(title1)) {
            txtOptDepth = 1;
        }
        if (!ObjectUtils.isEmpty(title2)) {
            txtOptDepth = 2;
        }
        if (optionTxt.getOptDepth() != txtOptDepth) {
            log.info("[ORDER_CREATE_ERROR_5047] -  orgDepth:{}, depth:{}", optionTxt.getOptDepth(), orderOpt.getDepth());
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5047);
        }
    }

}
