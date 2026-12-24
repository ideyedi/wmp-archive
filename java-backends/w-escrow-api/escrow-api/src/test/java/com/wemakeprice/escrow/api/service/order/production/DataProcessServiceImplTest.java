package com.wemakeprice.escrow.api.service.order.production;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import com.wemakeprice.escrow.api.mapper.order.OrderMapper;
import com.wemakeprice.escrow.common.dto.order.production.OrderPromotion;
import com.wemakeprice.escrow.common.dto.order.production.PurchaseMart;
import com.wemakeprice.escrow.common.dto.prod.MartProdBranch;
import com.wemakeprice.escrow.common.dto.prod.MartPromotion;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import java.text.ParseException;
import java.text.SimpleDateFormat;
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
public class DataProcessServiceImplTest {

    @InjectMocks
    private DataProcessServiceImpl dataProcessService;

    @Mock
    private OrderMapper orderMapper;

    private long orderNo = 1L;

    @Test
    public void testCreatePurchaseMart() throws ParseException {
        // given
        SimpleDateFormat fm = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        PurchaseMart purchaseMart = new PurchaseMart();
        purchaseMart.setPurchaseNo(52470);
        purchaseMart.setAgreeAlterProd(true);
        purchaseMart.setBranchId("GS_00001");
        purchaseMart.setBranchName("삼성디지털점");
        purchaseMart.setDeliveryId("100001");
        purchaseMart.setMartType("GSFRESH");
        purchaseMart.setDeliveryStartDt(fm.parse("2019-11-11 12:20:30"));
        purchaseMart.setDeliveryEndDt(fm.parse("2019-12-11 13:50:00"));

        // when
        dataProcessService.createPurchaseMart(purchaseMart);

        // then
        verify(orderMapper).createPurchaseMart(purchaseMart);
        assertThat(purchaseMart.getRegDt()).isNotEmpty();
    }

    @Test
    public void testCreateOrderPromotion() {
        // given
        OrderPromotion orderPromotion = new OrderPromotion();
        orderPromotion.setOrderNo(orderNo);
        orderPromotion.setPromotionType("ONEMORE");
        orderPromotion.setPromotionId("Npro01");
        orderPromotion.setRegDt(DateTimeUtils.getToday());

        MartPromotion martPromotion = new MartPromotion();
        martPromotion.setPromotionId("Npro01");

        List<MartPromotion> martPromotions = Lists.newArrayList();
        martPromotions.add(martPromotion);

        Map<String, List<MartPromotion>> promotions = new HashMap<>();
        promotions.put("ONEMORE", martPromotions);

        MartProdBranch martProdBranch = new MartProdBranch();
        martProdBranch.setPromotions(promotions);

        // when
        dataProcessService.createOrderPromotion(promotions, orderNo);

        // then
        verify(orderMapper).createOrderPromotion(orderPromotion);
        assertThat(orderPromotion.getRegDt()).isNotEmpty();
    }
}
