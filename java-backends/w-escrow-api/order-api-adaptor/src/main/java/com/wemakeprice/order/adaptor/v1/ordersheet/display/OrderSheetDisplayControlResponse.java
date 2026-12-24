package com.wemakeprice.order.adaptor.v1.ordersheet.display;

import com.wemakeprice.order.adaptor.v1.ordersheet.user.CertificationMethod;
import io.swagger.annotations.ApiModelProperty;
import java.util.List;
import java.util.Map;
import lombok.Data;

@Data
public class OrderSheetDisplayControlResponse {
    @ApiModelProperty(value = "기본 배송지 배송지역유형", required = true)
    private String shipAreaType;

    @ApiModelProperty(value = "인증방법")
    private CertificationMethod certificationMethod = CertificationMethod.NONE;

    @ApiModelProperty(value = "배너 맵")
    private Map<String, OrderBannerResponse> orderBannerMap;

    @ApiModelProperty(value = "PC 용 배너 정보")
    private OrderBannerResponse orderBannerForWeb;

    @ApiModelProperty(value = "모바일 용 띠배너 정보")
    private List<MobileBannerResponse> mobileBannerList;
}
