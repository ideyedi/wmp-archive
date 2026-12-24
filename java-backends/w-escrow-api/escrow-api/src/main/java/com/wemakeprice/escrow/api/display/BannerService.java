package com.wemakeprice.escrow.api.display;

import com.wemakeprice.escrow.common.dto.display.banner.Banner;
import com.wemakeprice.escrow.common.dto.display.banner.Link;
import com.wemakeprice.escrow.support.client.api.FrontApiClient;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.adaptor.v1.ordersheet.display.MobileBannerResponse;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class BannerService {

    private final FrontApiClient frontApiClient;

    @Value("${channel-id.toss}")
    private Long tossChannelId;

    /**
     * 주문서 제휴전용 띠배너 조회
     */
    public List<MobileBannerResponse> getAffiliateMobileBanners(final Long channelId, final UserAgentType userAgentType) {
        // 모바일 전용
        if (!(UserAgentType.MWEB.equals(userAgentType) || UserAgentType.APP.equals(userAgentType))) {
            return Collections.emptyList();
        }

        // 띠배너 조회
        List<Banner> banners = Collections.emptyList();
        if (tossChannelId.equals(channelId)) {
            banners = this.getTossLineBanner(userAgentType);
        }

        return banners.stream()
            .map(this::convertToMobileBanner)
            .collect(Collectors.toList());
    }

    /**
     * 주문서 토스 띠배너 조회
     */
    private List<Banner> getTossLineBanner(final UserAgentType userAgentType) {
        try {
            return frontApiClient.getTossLineBanner(userAgentType.name());

        } catch (Exception e) {
            log.warn("[주문서 띠배너(토스전용) 조회 에러]:: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    private MobileBannerResponse convertToMobileBanner(Banner banner) {
        Link link = banner.getLink();

        return MobileBannerResponse.builder()
            .type(link.getType())
            .value(link.getValue())
            .label(link.getLabel())
            .imgUrl(link.getImgUrl())
            .imgAlt(link.getImgAlt())
            .option(link.getOption())
            .build();
    }
}
