package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
import com.wemakeprice.escrow.api.service.order.product.DataProcessService;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.prod.Item;
import com.wemakeprice.escrow.common.dto.prod.Option;
import com.wemakeprice.escrow.common.dto.prod.OptionSelValue;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TRANS_TYPE_D;

/**
 * Created by we on 2017- 11- 29.
 */
@Service
@Slf4j
public class OrderItemLogic {
    @Autowired
    private OrderCreateParamSet orderCreateParamSet;
    @Autowired
    private DataProcessService dataProcessService;

    /**
     * 직매입 상품에 대한 자재 정보를 저장한다.
     *
     * @param bundleList
     * @param prodMapApi
     */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void createOrderItem(List<Bundle> bundleList, Map<Long, Prod> prodMapApi) {

        for (Bundle bundle : bundleList) {
            for (OrderProd orderProd : bundle.getOrderProdList()) {
                for (OrderOpt orderOpt : orderProd.getOrderOpt()) {
                    Prod resultProd = prodMapApi.get(orderProd.getProdNo());
                    this.createOrderItemProcess(resultProd, orderProd, orderOpt);
                }
            }

        }
    }

    /**
     * 자재정보 생성
     * // TODO: 2017- 12- 30  자재정보 존재유무에 대한 검증을 Validation으로 옮겨야함.
     *
     * @param resultProd
     * @param orderProd
     * @param orderOpt
     */
    private void createOrderItemProcess(Prod resultProd, OrderProd orderProd, OrderOpt orderOpt) {
        //직매입상품만 자재정보 입력
        if (resultProd.getBasic().getTransType().equals(ORDER_PROD_TRANS_TYPE_D)) {
            Option option = resultProd.getOption();
            OptionSelValue optionSelValue = option.getSel().getSelectedOption(orderOpt.getOptNo()).get();
            this.createOrderItemDataProcess(optionSelValue.getItemList(), orderProd.getOrderNo(), orderOpt.getOrderOptNo(), orderOpt.getOptNo(), orderProd.getProdNo());
        }
    }

    /**
     * 자재정보를 DB에 저장한다.
     *
     * @param itemList
     * @param orderNo
     * @param orderOptNo
     * @param optNo
     * @param prodNo
     */
    private void createOrderItemDataProcess(List<Item> itemList, long orderNo, long orderOptNo, long optNo, long prodNo) {
        for (Item each : itemList) {
            dataProcessService.createOrderItem(
                    orderCreateParamSet.createOrderItem(orderNo, orderOptNo, each.getItemNo(), optNo, prodNo, each.getItemCount(), each.getSalePrice())
            );
        }
    }

}
