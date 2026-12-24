package com.wemakeprice.escrow.api.service.order.production;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.wemakeprice.escrow.api.service.order.product.DataProcessService;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.MartProdBranch;
import com.wemakeprice.escrow.common.dto.prod.MartPromotion;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class OrderPromotionLogicTest {

    @InjectMocks
    OrderPromotionLogic orderPromotionLogic;

    @Mock
    DataProcessService dataProcessService;

    private long prodNo = 1L;
    private long orderNo = 2L;

    private Basic aBasic() {
        Basic basic = new Basic();
        basic.setProdNo(prodNo);
        return basic;
    }

    private List<Bundle> aBundles() {
        OrderProd orderProd = new OrderProd();
        orderProd.setProdNo(prodNo);
        orderProd.setOrderNo(orderNo);

        List<OrderProd> orderProds = Lists.newArrayList();
        orderProds.add(orderProd);

        Bundle bundle = new Bundle();
        bundle.setOrderProdList(orderProds);

        List<Bundle> bundles = Lists.newArrayList();
        bundles.add(bundle);
        return bundles;
    }

    private Map<String, List<MartPromotion>> aPromotions() {
        String promotionId = "Npro01";
        String promotionType = "ONEMORE";

        MartPromotion martPromotion = new MartPromotion();
        martPromotion.setPromotionId(promotionId);

        List<MartPromotion> martPromotions = Lists.newArrayList();
        martPromotions.add(martPromotion);

        Map<String, List<MartPromotion>> promotions = new HashMap<>();
        promotions.put(promotionType, martPromotions);
        return promotions;
    }

    @Test
    public void createOrderPromotionPromotionsIsNotNullTest() {
        // given
        MartProdBranch martProdBranch = new MartProdBranch();
        martProdBranch.setPromotions(aPromotions());

        Prod prod = new Prod();
        prod.setMartProdBranch(martProdBranch);
        prod.setBasic(aBasic());

        Map<Long, Prod> prodMap = new HashMap<>();
        prodMap.put(prodNo, prod);

        // when
        orderPromotionLogic.createOrderPromotion(aBundles(), prodMap);

        // then
        verify(dataProcessService).createOrderPromotion(prod.getMartProdBranch().getPromotions(), orderNo);
    }

    @Test
    public void createOrderPromotionMartProdBranchIsNullTest() {
        // given
        MartProdBranch martProdBranch = new MartProdBranch();
        martProdBranch.setPromotions(aPromotions());

        Prod prod = new Prod();
        prod.setMartProdBranch(null);
        prod.setBasic(aBasic());

        Map<Long, Prod> prodMap = new HashMap<>();
        prodMap.put(prodNo, prod);

        // when
        orderPromotionLogic.createOrderPromotion(aBundles(), prodMap);

        // then
        prod.setMartProdBranch(martProdBranch);
        verify(dataProcessService, never()).createOrderPromotion(prod.getMartProdBranch().getPromotions(), orderNo);
    }

    @Test
    public void createOrderPromotionPromotionsIsNullTest() {
        // given
        MartProdBranch martProdBranch = new MartProdBranch();
        martProdBranch.setPromotions(null);

        Prod prod = new Prod();
        prod.setMartProdBranch(martProdBranch);
        prod.setBasic(aBasic());

        Map<Long, Prod> prodMap = new HashMap<>();
        prodMap.put(prodNo, prod);

        // when
        orderPromotionLogic.createOrderPromotion(aBundles(), prodMap);

        // then
        verify(dataProcessService, never()).createOrderPromotion(prod.getMartProdBranch().getPromotions(), orderNo);
    }
}