package com.wemakeprice.escrow.api.service.orderComplete;

import com.google.common.collect.Sets;
import com.wemakeprice.escrow.api.service.cart.PrdService;
import com.wemakeprice.escrow.common.dto.common.AdditionalOrderCompleteInfo;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.boot.test.rule.OutputCapture;

import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class OrderCompleteAdditionalFinderTest {
    @Mock
    private PrdService prdService;

    @InjectMocks
    private OrderCompleteAdditionalFinder orderCompleteAdditionalFinder;

    @Rule
    public OutputCapture outputCapture = new OutputCapture();

    @Test
    public void 주문완료상품_조회시_상품카테고리_조회에서_예외가_발생하더라도_정상() {
        //given

        Set<Long> prodNoSet = Sets.newHashSet(1L,2L);

        given(prdService.findAdditionalOrderCompleteInfoByProdNos(prodNoSet)).willThrow(new RuntimeException("카테고리 조회 실패"));

        //when
        Map<Long, AdditionalOrderCompleteInfo> resultMap = orderCompleteAdditionalFinder.find(prodNoSet);

        //then
        verify(prdService).findAdditionalOrderCompleteInfoByProdNos(prodNoSet);
        assertThat(resultMap).isEmpty();
        assertThat(outputCapture.toString()).contains("주문완료조회시 상품 카테고리 조회에 실패했습니다. ProdNo : ");
    }
}
