package com.wemakeprice.escrow.common.dto.ad;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.ToString;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

@ToString
@Getter
public class AiPlusAdRequest {

    @JsonProperty(required = true)
    private final String pageCode; // 영역 코드 (CART_PERSONAL)
    @JsonProperty(required = true)
    private final String os; // 플랫폼 타입 (pc, mweb, android, mweb)

    @JsonProperty("version")
    private final String appVersion; // app 버전
    private final String targetCode; // dev/qa/stg에서만 사용, prod 미사용
    private final Integer minQuantity; // 추천 상품  최소 개수
    private final Integer maxQuantity; // 추천 상품  최소 개수


    public String makeQueryString() {
        StringBuilder param = new StringBuilder("?");
        param.append("pageCode=").append(this.pageCode);
        param.append("&os=").append(this.os);

        if (StringUtils.hasText(this.appVersion)) {
            param.append("&appVersion=").append(this.appVersion);
        }
        if (StringUtils.hasText(this.targetCode)) {
            param.append("&targetCode=").append(this.targetCode);
        }
        if (this.minQuantity != null) {
            param.append("&minQuantity=").append(this.minQuantity);
        }
        if (this.maxQuantity != null) {
            param.append("&maxQuantity=").append(this.maxQuantity);
        }

        return param.toString();
    }


    /*******************************************************************************************
     * Builder
     *******************************************************************************************/
    private AiPlusAdRequest(CartRecommendRequestBuilder builder) {
        this.pageCode = builder.pageCode;
        this.os = builder.os;
        this.appVersion = builder.appVersion;
        this.targetCode = builder.targetCode;
        this.minQuantity = builder.minQuantity;
        this.maxQuantity = builder.maxQuantity;
    }

    public static CartRecommendRequestBuilder builder(String pageCode, String os) {
        return new CartRecommendRequestBuilder(pageCode, os);
    }

    public static class CartRecommendRequestBuilder {

        private final String pageCode;
        private final String os;
        private String appVersion;
        private String targetCode;
        private Integer minQuantity;
        private Integer maxQuantity;

        public CartRecommendRequestBuilder(String pageCode, String os) {
            if (ObjectUtils.isEmpty(pageCode) || ObjectUtils.isEmpty(os)) {
                throw new IllegalArgumentException("Invalid arguments.");
            }

            this.pageCode = pageCode;
            this.os = os;
        }

        public CartRecommendRequestBuilder appVersion(String appVersion) {
            this.appVersion = appVersion;
            return this;
        }

        public CartRecommendRequestBuilder targetCode(String targetCode) {
            this.targetCode = targetCode;
            return this;
        }

        public CartRecommendRequestBuilder minQuantity(Integer minQuantity) {
            this.minQuantity = minQuantity;
            return this;
        }

        public CartRecommendRequestBuilder maxQuantity(Integer maxQuantity) {
            this.maxQuantity = maxQuantity;
            return this;
        }

        public AiPlusAdRequest build() {
            return new AiPlusAdRequest(this);
        }
    }
}
