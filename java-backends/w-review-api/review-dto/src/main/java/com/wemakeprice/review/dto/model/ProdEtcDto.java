package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 마이페이지 뷰 모델 - PC")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class ProdEtcDto {

    @JsonProperty
    @ApiModelProperty(notes = "상품 성인딜 여부(Y:제한사용, N:제한미사용)")
    private String adultLimitYn;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기 노출여부(P:평점만 노출, N:제한없음)")
    private String reviewDispYn;

    @JsonProperty
    @ApiModelProperty(notes = "승계된 상품의 딜 아이디")
    private Long dealId;

    @JsonProperty
    @ApiModelProperty(notes = "승계된 상품의 옵션 아이디")
    private Long optionId;

    @JsonIgnore
    public Boolean isExposeReview() {
        return reviewDispYn.equals("N");
    }
}
