//package com.wemakeprice.escrow.api.service.partner.impl;
//
//import com.wemakeprice.escrow.api.service.partner.PartnerService;
//import com.wemakeprice.escrow.common.dto.partner.AffiliateChannelInfo;
//import com.wemakeprice.escrow.common.dto.partner.DealPartnerInfoDto;
//import com.wemakeprice.escrow.common.dto.response.ApiName;
//import com.wemakeprice.green.web.client.ResourceClient;
//import com.wemakeprice.green.web.client.model.ResponseObject;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.core.ParameterizedTypeReference;
//import org.springframework.stereotype.Service;
//
//@Service("PartnerService")
//public class PartnerServiceImpl implements PartnerService {
//
//    @Autowired
//    private ResourceClient resourceClient;
//
//    /**
//     * shipping api에서 파트너 정보 조회
//     *
//     * @param partnerId
//     * @return
//     * @throws Exception
//     */
//    @Override
//    public DealPartnerInfoDto getDealPartnerInfo(String partnerId) {
//        String apiUri = ApiName.GET_PARTNER_INFO.getPath() + "?partnerId=" + partnerId;
//        ResponseObject<DealPartnerInfoDto> responseObject = resourceClient.getForResponseObject(
//                "frontPartner", apiUri, new ParameterizedTypeReference<ResponseObject<DealPartnerInfoDto>>(){}
//        );
//        return responseObject.getData();
//    }
//
//    /**
//     * 제휴 채널 정보 조회
//     * @param channelId
//     * @return
//     */
//    @Override
//    public AffiliateChannelInfo getAffiliateChannelInfo(Long channelId) {
//        if (channelId == null || channelId <= 0) {
//            return null;
//        }
//        String apiUri = ApiName.GET_AFFILIATE_CHANNEL_INFO.getPath() + "?channelId=" + channelId;
//        ResponseObject<AffiliateChannelInfo> responseObject = resourceClient.getForResponseObject(
//                "frontPartner", apiUri, new ParameterizedTypeReference<ResponseObject<AffiliateChannelInfo>>(){}
//        );
//        return responseObject.getData();
//    }
//
//}
