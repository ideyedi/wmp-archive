package com.wemakeprice.order.adaptor.v1.ordersheet.display;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
@JsonInclude(Include.NON_NULL)
public class MobileBannerResponse {

    @Schema(description = "링크 유형")
    private final String type;

    @Schema(description = "링크 값")
    private final String value;

    @Schema(description = "텍스트에 링크를 걸 경우 텍스트 문자열")
    private final String label;

    @Schema(description = "링크이미지 url")
    private final String imgUrl;

    @Schema(description = "링크이미지 alt")
    private final String imgAlt;

    @Schema(description = "부가정보")
    private final Map<String, Object> option;

    @Builder
    private MobileBannerResponse(String type, String value, String label, String imgUrl, String imgAlt, Map<String, Object> option) {
        this.type = type;
        this.value = value;
        this.label = label;
        this.imgUrl = imgUrl;
        this.imgAlt = imgAlt;
        this.option = option;
    }
}
