package com.wemakeprice.order.product;

import com.wemakeprice.escrow.api.service.cart.PrdService;
import com.wemakeprice.escrow.api.service.cart.PrdServiceHelper;
import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.escrow.common.dto.prod.OptionProd;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.user.User;
import java.util.Collections;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@AllArgsConstructor
public class ProductService {
    private PrdService prdService;

    public List<Prod> getProducts(DealCartSave dealCartSave, User user) {
        // fdeal-api) 대상상품정보를 조회한다.
        return prdService.optionSelectV2(PrdServiceHelper.createProdOptionsFrom(dealCartSave), PrdServiceHelper.DBType.SLAVE, user.getMid());
    }

    /**
     * fdeal-api 상품가격 조회
     */
    public List<Prod> getProducts(DealCartSave dealCartSave) {
        try {
            List<OptionProd> optionProds = PrdServiceHelper.createProdOptionsFrom(dealCartSave);
            return prdService.optionSelectV2(optionProds, PrdServiceHelper.DBType.SLAVE, dealCartSave.getMid());
        } catch (Exception e) {
            log.error("fdeal-api 상품가격 조회 연동 오류", e);
            return Collections.emptyList();
        }
     }
}
