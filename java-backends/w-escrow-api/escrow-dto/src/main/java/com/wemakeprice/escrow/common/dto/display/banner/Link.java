package com.wemakeprice.escrow.common.dto.display.banner;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
public class Link {

    @Schema(description = "링크 유형")
    private String type;

    @Schema(description = "링크 값")
    private String value;

    @Schema(description = "텍스트에 링크를 걸 경우 텍스트 문자열")
    private String label;

    @Schema(description = "링크이미지 url")
    private String imgUrl;

    @Schema(description = "링크이미지 width")
    private Integer imgWidth;

    @Schema(description = "링크이미지 height")
    private Integer imgHeight;

    @Schema(description = "링크이미지 alt")
    private String imgAlt;

    @Schema(description = "부가정보")
    private Map<String, Object> option;
}
