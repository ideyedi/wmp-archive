package com.wemakeprice.escrow.api.service.cart;

import com.google.common.collect.ImmutableSet;
import com.wemakeprice.escrow.api.core.gateway.ResourceClientWrapper;
import com.wemakeprice.escrow.common.dto.common.AdditionalOrderCompleteInfo;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.core.ParameterizedTypeReference;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class PrdServiceImplTest {

    @Mock
    private ResourceClientWrapper resourceClientWrapper;

    @InjectMocks
    private PrdService prdService;

    @Test
    public void 상품카테고리조회시_상품번호목록이_생성되지_않으면_상품API를_호출하지않고_빈값을_리턴함() {
        //given
        Set<Long> prodNoSet = new HashSet<>();
        prodNoSet.add(null);

        //when
        Map<Long, AdditionalOrderCompleteInfo> prodNoCategoryMap = prdService.findAdditionalOrderCompleteInfoByProdNos(prodNoSet);

        //then
        assertThat(prodNoCategoryMap).isEmpty();
        verify(resourceClientWrapper, never()).getForResponseObject(anyString(), anyString(), any(ParameterizedTypeReference.class));
    }

    @Test
    public void 상품카테고리조회시_상품번호목록이_비었으면_빈값을_상품API를_호출하지않고_빈값을_리턴함() {
        //given
        Set<Long> prodNoSet = Collections.emptySet();

        //when
        Map<Long, AdditionalOrderCompleteInfo> prodNoCategoryMap = prdService.findAdditionalOrderCompleteInfoByProdNos(prodNoSet);

        //then
        assertThat(prodNoCategoryMap).isEmpty();
        verify(resourceClientWrapper, never()).getForResponseObject(anyString(), anyString(), any(ParameterizedTypeReference.class));
    }

    @Test
    public void 상품카테고리조회시_상품번호목록이_있으면_상품API를_호출한다() {
        //given
        Set<Long> prodNoSet = ImmutableSet.of(1L, 2L);

        //when
        prdService.findAdditionalOrderCompleteInfoByProdNos(prodNoSet);

        //then
        verify(resourceClientWrapper).getForResponseObject(anyString(), anyString(), any(ParameterizedTypeReference.class));
    }
}
