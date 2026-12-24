package com.wemakeprice.escrow.api.service.order.realtime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wemakeprice.escrow.api.service.order.realtime.cjoshop.RealTimeCheckCjoShop;
import com.wemakeprice.escrow.api.service.order.realtime.gsshop.RealTimeCheckGsShop;
import com.wemakeprice.escrow.api.service.order.realtime.hnsmall.RealTimeCheckHnsMall;
import com.wemakeprice.escrow.api.service.slave.order.OrderPartnerRealTimeSlaveService;
import com.wemakeprice.escrow.common.dto.realtime.PartnerStockMapping;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class RealTimeCheckServicePartnerTest {

    @InjectMocks
    private RealTimeCheckServicePartner realTimeCheckServicePartner;
    @Mock
    private OrderPartnerRealTimeSlaveService orderPartnerRealTimeSlaveService;
    @Mock
    private RealTimeCheckGsShop realTimeStockCheckGsShop;
    @Mock
    private RealTimeCheckCjoShop realTimeStockCheckCjoShop;
    @Mock
    private RealTimeCheckHnsMall realTimeStockCheckHnsMall;

    @Test
    public void test_realtime_check_gs() throws Exception {

        List<PartnerStockMapping> partnerStockMappingList = this.createGSStockMappingList();
        List<String> gsPartnerIds = Collections.singletonList("gsshopapi");

        when(orderPartnerRealTimeSlaveService.selectOrderRealTimeMappingUrl(anyList())).thenReturn(partnerStockMappingList);

        realTimeCheckServicePartner.check(any(), gsPartnerIds);
        verify(realTimeStockCheckGsShop).stockCheck(any(), any());
        verify(realTimeStockCheckCjoShop, never()).stockCheck(any(), any());
        verify(realTimeStockCheckHnsMall, never()).stockCheck(any(), any());
    }

    @Test
    public void test_realtime_check_cjo() throws Exception {

        List<PartnerStockMapping> partnerStockMappingList = this.createCJOStockMappingList();
        List<String> cjoPartnerIds = Collections.singletonList("cjmall0");

        when(orderPartnerRealTimeSlaveService.selectOrderRealTimeMappingUrl(anyList())).thenReturn(partnerStockMappingList);

        realTimeCheckServicePartner.check(any(), cjoPartnerIds);
        verify(realTimeStockCheckCjoShop).stockCheck(any(), any());
        verify(realTimeStockCheckGsShop, never()).stockCheck(any(), any());
        verify(realTimeStockCheckHnsMall, never()).stockCheck(any(), any());
    }

    @Test
    public void test_realtime_check_hns() throws Exception {

        List<PartnerStockMapping> partnerStockMappingList = this.createHnSStockMappingList();
        List<String> hnsPartnerIds = Collections.singletonList("hnsmall");

        when(orderPartnerRealTimeSlaveService.selectOrderRealTimeMappingUrl(anyList())).thenReturn(partnerStockMappingList);

        realTimeCheckServicePartner.check(any(), hnsPartnerIds);
        verify(realTimeStockCheckHnsMall).stockCheck(any(), any());
        verify(realTimeStockCheckGsShop, never()).stockCheck(any(), any());
        verify(realTimeStockCheckCjoShop, never()).stockCheck(any(), any());
    }

    private List<PartnerStockMapping> createGSStockMappingList() {

        PartnerStockMapping gsStockMapping = new PartnerStockMapping();
        gsStockMapping.setPartnerId("gsshopapi");
        gsStockMapping.setPartnerNm("GSShop");
        gsStockMapping.setPartnerMappingUrl("http://btob.gsshop.com/api/order/gsOrdPsblChk/1036.gs");
        gsStockMapping.setUseYn("Y");

        return Collections.singletonList(gsStockMapping);
    }

    private List<PartnerStockMapping> createCJOStockMappingList() {

        PartnerStockMapping cjoStockMapping = new PartnerStockMapping();
        cjoStockMapping.setPartnerId("cjmall0");
        cjoStockMapping.setPartnerNm("CJOShop");
        cjoStockMapping.setPartnerMappingUrl("http://partner.cjmall.com/WemapStockInfo.jsp");
        cjoStockMapping.setUseYn("Y");

        return Collections.singletonList(cjoStockMapping);
    }

    private List<PartnerStockMapping> createHnSStockMappingList() {

        PartnerStockMapping hnsStockMapping = new PartnerStockMapping();
        hnsStockMapping.setPartnerId("hnsmall");
        hnsStockMapping.setPartnerNm("HnSMall");
        hnsStockMapping.setPartnerMappingUrl("https://api.hnsmall.com:1443/ptn/TP06.json");
        hnsStockMapping.setUseYn("Y");

        return Collections.singletonList(hnsStockMapping);
    }
}
