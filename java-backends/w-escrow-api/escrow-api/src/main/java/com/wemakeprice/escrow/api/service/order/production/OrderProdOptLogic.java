package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.product.DataProcessService;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.prod.Option;
import com.wemakeprice.escrow.common.dto.prod.OptionSelValue;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.order.product.ProductType;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Created by escrow on 2017- 11- 29.
 */
@RequiredArgsConstructor
@Service
public class OrderProdOptLogic {

    private final OrderCreateParamSet orderCreateParamSet;
    private final DataProcessService dataProcessService;

    /**
     * 주문관련 테이블 저장
     * 상품 옵션 정보 저장
     */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void createOrderProdOpt(List<Bundle> bundleList, Map<Long, Prod> prodMapApi) {
        for (Bundle bundle : bundleList) {
            for (OrderProd orderProd : bundle.getOrderProdList()) {
                this.createProdOptProcess(orderProd, prodMapApi);
            }
        }
    }

    /**
     * 1. ORDER_OPT 테이블 생성
     * 2. 옵션별 구매수량 INSERT (STOCK_BUY)
     * 3. 남은재고 수량 UPDATE (STOCK_SELL.REMAIN_QTY)
     */
    private void createProdOptProcess(OrderProd orderProd, Map<Long, Prod> prodMapApi) {
        if (orderProd == null) {
            throw InvalidRequestParameterException.create(EscrowApiResult.INVALID_REQUEST_PARAMETER);
        }

        for (OrderOpt orderOpt : orderProd.getOrderOpt()) {
            Prod resultProd = prodMapApi.get(orderProd.getProdNo());
            orderCreateParamSet.setOrderOpt(orderOpt, resultProd, orderProd);
            Option option = resultProd.getOption();

            // 업체옵션상품코드 조회
            OptionSelValue optionSelValue = option.getSel().getSelectedOption(orderOpt.getOptNo()).get();
            String sellerOptCd = optionSelValue.getSellerOptCd();

            // 티켓상품이면서 옵션업체코드가 없는경우 상품업체코드 저장함
            if (StringUtils.isEmpty(sellerOptCd)
                    && (ProductType.E_TICKET.getCode().equals(orderProd.getProdType()) || ProductType.LOCAL.getCode().equals(orderProd.getProdType()))) {
                orderOpt.setSellerOptCd(orderProd.getSellerProdCd());
            } else {
                orderOpt.setSellerOptCd(sellerOptCd);
            }

            // 주문 옵션정보 저장
            dataProcessService.createOrderOpt(orderOpt);
        }
    }
}
