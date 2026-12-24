package com.wemakeprice.escrow.api.service.partner;

import com.wemakeprice.escrow.common.dto.partner.AffiliateChannelInfo;
import com.wemakeprice.escrow.common.dto.partner.DealPartnerInfoDto;
import com.wemakeprice.escrow.common.dto.response.ApiName;
import com.wemakeprice.escrow.common.dto.response.ApiType;
import com.wemakeprice.green.web.client.ResourceClient;
import com.wemakeprice.green.web.client.model.ResponseObject;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PartnerService {

    private final ResourceClient resourceClient;

    /**
     * shipping api에서 파트너 정보 조회
     */
    public DealPartnerInfoDto getDealPartnerInfo(String partnerId) {
        String apiUri = ApiName.GET_PARTNER_INFO.getPath() + "?partnerId=" + partnerId;
        ResponseObject<DealPartnerInfoDto> responseObject = resourceClient.getForResponseObject(
            ApiType.FRONT_PARTNER.getId(), apiUri, new ParameterizedTypeReference<ResponseObject<DealPartnerInfoDto>>(){}
        );
        return responseObject.getData();
    }

    /**
     * 제휴 채널 정보 조회
     */
    public AffiliateChannelInfo getAffiliateChannelInfo(Long channelId) {
        if (channelId == null || channelId <= 0) {
            return null;
        }
        String apiUri = ApiName.GET_AFFILIATE_CHANNEL_INFO.getPath() + "?channelId=" + channelId;
        ResponseObject<AffiliateChannelInfo> responseObject = resourceClient.getForResponseObject(
            ApiType.FRONT_PARTNER.getId(), apiUri, new ParameterizedTypeReference<ResponseObject<AffiliateChannelInfo>>(){}
        );
        return responseObject.getData();
    }

    /**
     * 판매업체 선물하기 사용여부 조회
     */
    public String getSellerGiftOrderYn(String partnerId) {
        String apiUri = ApiName.GET_SELLER_GIFT_ORDER_YN.getPath() + "?partnerId=" + partnerId;
        ResponseObject<String> responseObject = resourceClient.getForResponseObject(
            ApiType.PARTNER.getId(), apiUri, new ParameterizedTypeReference<ResponseObject<String>>(){}
        );
        return responseObject.getData();
    }
}
