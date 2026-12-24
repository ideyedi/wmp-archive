package com.wemakeprice.escrow.api.service.partner.impl;

import com.wemakeprice.escrow.api.service.partner.PartnerService;
import com.wemakeprice.escrow.common.dto.partner.DealPartnerInfoDto;
import com.wemakeprice.escrow.common.dto.response.ApiName;
import com.wemakeprice.green.web.client.ResourceClient;
import com.wemakeprice.green.web.client.model.ResponseObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.core.ParameterizedTypeReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class PartnerServiceImplTest {

    @InjectMocks
    PartnerService partnerService;

    @Mock
    ResourceClient resourceClient;

    @Test
    public void getDealPartnerInfoTest() {
        // given
        String partnerId = "escrow";

        DealPartnerInfoDto expectedDealPartnerInfoDto = new DealPartnerInfoDto();
        expectedDealPartnerInfoDto.setPartnerId(partnerId);

        ResponseObject responseObject = new ResponseObject();
        responseObject.setData(expectedDealPartnerInfoDto);

        given(resourceClient.getForResponseObject("frontPartner", ApiName.GET_PARTNER_INFO.getPath() + "?partnerId=" + partnerId
            , new ParameterizedTypeReference<ResponseObject<DealPartnerInfoDto>>(){})).willReturn(responseObject);

        // when
        DealPartnerInfoDto dealPartnerInfoDto = partnerService.getDealPartnerInfo(partnerId);

        // then
        assertThat(dealPartnerInfoDto.getPartnerId()).isEqualTo(partnerId);
    }
}
