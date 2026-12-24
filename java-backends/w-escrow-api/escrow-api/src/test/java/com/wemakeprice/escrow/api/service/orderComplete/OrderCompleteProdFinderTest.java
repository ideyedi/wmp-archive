package com.wemakeprice.escrow.api.service.orderComplete;

import com.wemakeprice.escrow.api.mapper.order.OrderCompleteMapper;
import com.wemakeprice.escrow.common.dto.common.AdditionalOrderCompleteInfo;
import com.wemakeprice.escrow.common.dto.order.complete.OrderCompleteProd;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class OrderCompleteProdFinderTest {

    @Mock
    private OrderCompleteMapper orderCompleteMapper;

    @Mock
    private OrderCompleteAdditionalFinder orderCompleteAdditionalFinder;

    @Mock
    private OrderCompleteMartFinder orderCompleteMartFinder;

    @InjectMocks
    private OrderCompleteProdFinder orderCompleteProdFinder;

    private long orderNo = 2L;

    @Test
    public void 주문완료상품_조회_정상() {
        //given
        long purchaseNo = 1L;
        List<OrderProd> orderProds = createOrderProds(1L, 2L);
        List<OrderOpt> orderOpts = createOrderOpts(3L, 4L, 5L);
        Set<Long> prodNoSet = orderProds.stream()
                .map(OrderProd::getProdNo)
                .collect(Collectors.toSet());

        given(orderCompleteMapper.selectOrderCompleteProdInfo(purchaseNo)).willReturn(orderProds);
        given(orderCompleteMapper.selectOrderCompleteOrderOpt(orderNo)).willReturn(orderOpts);
        given(orderCompleteAdditionalFinder.find(prodNoSet)).willReturn(createAdditionalOrderCompleteInfoMap(orderProds));

        //when
        List<OrderCompleteProd> orderCompleteProdList = orderCompleteProdFinder.findOrderCompleteProd(purchaseNo);

        //then
        assertThat(orderCompleteProdList).isNotEmpty();
        assertThat(orderCompleteProdList).hasSize(orderProds.size());
        orderCompleteProdList.forEach(orderCompleteProd -> {
            assertProdCategoryCode(orderCompleteProd);
            assertProdCategoryName(orderCompleteProd);
            assertOpt(orderCompleteProd, orderOpts.size());
        });

        verify(orderCompleteMartFinder).find(purchaseNo);
        verify(orderCompleteMapper).selectOrderCompleteProdInfo(purchaseNo);
        verify(orderCompleteMapper, times(orderProds.size())).selectOrderCompleteOrderOpt(orderNo);
        verify(orderCompleteAdditionalFinder).find(prodNoSet);
    }

    @Test
    public void 주문완료상품_조회시_카테고리가_없을때_정상() {
        //given
        long purchaseNo = 1L;
        List<OrderProd> orderProds = createOrderProds(1L, 2L);
        List<OrderOpt> orderOpts = createOrderOpts(3L, 4L, 5L);
        Set<Long> prodNoSet = orderProds.stream()
                .map(OrderProd::getProdNo)
                .collect(Collectors.toSet());

        given(orderCompleteMapper.selectOrderCompleteProdInfo(purchaseNo)).willReturn(orderProds);
        given(orderCompleteMapper.selectOrderCompleteOrderOpt(orderNo)).willReturn(orderOpts);
        given(orderCompleteAdditionalFinder.find(prodNoSet)).willReturn(Collections.emptyMap());

        //when
        List<OrderCompleteProd> orderCompleteProdList = orderCompleteProdFinder.findOrderCompleteProd(purchaseNo);

        //then
        assertThat(orderCompleteProdList).isNotEmpty();
        assertThat(orderCompleteProdList).hasSize(orderProds.size());
        orderCompleteProdList.forEach(orderCompleteProd -> {
            assertProdCategoryCode(orderCompleteProd);
            assertProdCategoryNameEmpty(orderCompleteProd);
            assertOpt(orderCompleteProd, orderOpts.size());
        });

        verify(orderCompleteMartFinder).find(purchaseNo);
        verify(orderCompleteMapper).selectOrderCompleteProdInfo(purchaseNo);
        verify(orderCompleteMapper, times(orderProds.size())).selectOrderCompleteOrderOpt(orderNo);
        verify(orderCompleteAdditionalFinder).find(prodNoSet);
    }


    @Test
    public void 주문완료상품_조회시_상품이_없더라도_정상() {
        //given
        long purchaseNo = 1L;
        List<OrderProd> orderProds = createOrderProds();
        Set<Long> prodNoSet = orderProds.stream()
                .map(OrderProd::getProdNo)
                .collect(Collectors.toSet());

        given(orderCompleteMapper.selectOrderCompleteProdInfo(purchaseNo)).willReturn(orderProds);

        //when
        List<OrderCompleteProd> orderCompleteProdList = orderCompleteProdFinder.findOrderCompleteProd(purchaseNo);

        //then
        assertThat(orderCompleteProdList).isEmpty();

        verify(orderCompleteMapper).selectOrderCompleteProdInfo(purchaseNo);
        verify(orderCompleteMapper, never()).selectOrderCompleteOrderOpt(orderNo);
        verify(orderCompleteMartFinder, never()).find(purchaseNo);
        verify(orderCompleteAdditionalFinder, never()).find(prodNoSet);
    }

    private void assertOpt(OrderCompleteProd orderCompleteProd, int optSize) {
        assertThat(orderCompleteProd.getOrderOpt()).hasSize(optSize);
    }

    private void assertProdCategoryCode(OrderCompleteProd orderCompleteProd) {
        assertThat(orderCompleteProd.getLcateCd()).isGreaterThan(0);
        assertThat(orderCompleteProd.getMcateCd()).isGreaterThan(0);
        assertThat(orderCompleteProd.getScateCd()).isGreaterThan(0);
        assertThat(orderCompleteProd.getDcateCd()).isGreaterThan(0);
    }

    private void assertProdCategoryName(OrderCompleteProd orderCompleteProd) {
        assertThat(orderCompleteProd.getLcateNm()).isNotEmpty();
        assertThat(orderCompleteProd.getMcateNm()).isNotEmpty();
        assertThat(orderCompleteProd.getScateNm()).isNotEmpty();
        assertThat(orderCompleteProd.getDcateNm()).isNotEmpty();
    }

    private void assertProdCategoryNameEmpty(OrderCompleteProd orderCompleteProd) {
        assertThat(orderCompleteProd.getLcateNm()).isNullOrEmpty();
        assertThat(orderCompleteProd.getMcateNm()).isNullOrEmpty();
        assertThat(orderCompleteProd.getScateNm()).isNullOrEmpty();
        assertThat(orderCompleteProd.getDcateNm()).isNullOrEmpty();
    }

    private List<OrderProd> createOrderProds(Long... prodNos) {
        List<Long> prodNoList = Arrays.asList(prodNos);

        return prodNoList.stream()
                .map(no -> {
                    ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
                    int cateCd = threadLocalRandom.nextInt(1, 100);
                    OrderProd orderProd = new OrderProd();
                    orderProd.setOrderNo(orderNo);
                    orderProd.setProdNo(no);
                    orderProd.setLcateCd(cateCd);
                    orderProd.setMcateCd(cateCd + 1);
                    orderProd.setScateCd(cateCd + 2);
                    orderProd.setDcateCd(cateCd + 3);
                    return orderProd;
                }).collect(Collectors.toList());
    }

    private List<OrderOpt> createOrderOpts(Long... optNos) {
        List<Long> optNoList = Arrays.asList(optNos);

        return optNoList.stream()
                .map(no -> {
                    OrderOpt orderOpt = new OrderOpt();
                    orderOpt.setOptNo(no);
                    return orderOpt;
                }).collect(Collectors.toList());
    }

    private Map<Long, AdditionalOrderCompleteInfo> createAdditionalOrderCompleteInfoMap(List<OrderProd> orderProds) {
        Map<Long, AdditionalOrderCompleteInfo> prodNoCategoryMap = new HashMap<>();

        orderProds.forEach(orderProd -> prodNoCategoryMap.put(orderProd.getProdNo(), createAdditionalOrderCompleteInfo(orderProd)));

        return prodNoCategoryMap;
    }

    private AdditionalOrderCompleteInfo createAdditionalOrderCompleteInfo(OrderProd orderProd) {
        AdditionalOrderCompleteInfo additionalOrderCompleteInfo = new AdditionalOrderCompleteInfo();

        additionalOrderCompleteInfo.setLcateCd(orderProd.getLcateCd());
        additionalOrderCompleteInfo.setLcateNm(String.valueOf(orderProd.getLcateCd()));
        additionalOrderCompleteInfo.setMcateCd(orderProd.getMcateCd());
        additionalOrderCompleteInfo.setMcateNm(String.valueOf(orderProd.getMcateCd()));
        additionalOrderCompleteInfo.setScateCd(orderProd.getScateCd());
        additionalOrderCompleteInfo.setScateNm(String.valueOf(orderProd.getScateCd()));
        additionalOrderCompleteInfo.setDcateCd(orderProd.getDcateCd());
        additionalOrderCompleteInfo.setDcateNm(String.valueOf(orderProd.getDcateCd()));

        return additionalOrderCompleteInfo;
    }
}