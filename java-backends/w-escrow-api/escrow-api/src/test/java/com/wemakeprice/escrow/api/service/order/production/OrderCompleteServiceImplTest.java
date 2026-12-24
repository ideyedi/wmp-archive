package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.api.mapper.order.OrderCompleteMapper;
import com.wemakeprice.escrow.api.mapper.order.PaymentSeedMapper;
import com.wemakeprice.escrow.api.service.orderComplete.OrderCompleteService;
import com.wemakeprice.escrow.common.dto.order.production.PurchaseMart;
import org.jetbrains.annotations.NotNull;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class OrderCompleteServiceImplTest {

    @InjectMocks
    private OrderCompleteService orderCompleteService;

    @Mock
    private DataProcessServiceImpl dataProcessService;

    @Mock
    private PaymentSeedMapper paymentSeedMapper;

    @Mock
    private OrderCompleteMapper orderCompleteMapper;

    @NotNull
    private PurchaseMart aPurchaseMart() {
        PurchaseMart purchaseMart = new PurchaseMart();
        SimpleDateFormat fm = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        purchaseMart.setPurchaseNo(52470);
        purchaseMart.setAgreeAlterProd(true);
        purchaseMart.setBranchId("GS_00001");
        purchaseMart.setBranchName("삼성디지털점");
        purchaseMart.setDeliveryId("100001");
        purchaseMart.setMartType("GSFRESH");
        try {
            purchaseMart.setDeliveryStartDt(fm.parse("2019-11-11 10:10:00"));
            purchaseMart.setDeliveryEndDt(fm.parse("2019-07-26 15:20:00"));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return purchaseMart;
    }

    @Test
    public void testDayOfWeek() {
        DateTime startDateTime = DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss").parseDateTime("2016-07-26 13:50:00");
        String result = DateTimeFormat.forPattern("yyyy년 MM월 dd일(E) HH:mm").withLocale(new Locale("ko")).print(startDateTime);
        assertThat(result).isEqualTo("2016년 07월 26일(화) 13:50");
    }

    @Test
    public void testSimpleDateFormat() {
        PurchaseMart purchaseMart = aPurchaseMart();
        String result = new SimpleDateFormat("yyyy년 MM월 dd일(E) HH:mm", Locale.KOREAN).format(purchaseMart.getDeliveryStartDt()) + " ~ "
            + new SimpleDateFormat("HH:mm").format(purchaseMart.getDeliveryEndDt());

        assertThat(result).isEqualTo("2019년 11월 11일(월) 10:10 ~ 15:20");
    }
}
