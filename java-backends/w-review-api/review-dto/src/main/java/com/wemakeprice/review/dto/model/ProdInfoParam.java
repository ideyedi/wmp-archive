package com.wemakeprice.review.dto.model;

import org.apache.ibatis.type.Alias;

import java.io.Serializable;

import io.swagger.annotations.Api;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder
@Api(description = "상품 관련 정보")
@Alias("prodInfoParam")
public class ProdInfoParam implements Serializable {
    private static final long serialVersionUID = 1980958298291161522L;

    private Long prodNo;

    private Long dealNo;

    private Long mId;

    private String sortCd;

    /**
     * 구매후기 리스트 출력 시에 전체 후기일 경우는 1, 포토 후기만 출력할 경우는 2
     * default value = 1;
     */
    @Builder.Default
    private int outputType = 1;

    private Integer page;

    private Integer limit;

    private Long offset;

    private Integer limitStart;

    // "pc" or "mobile"
    private String clientType;

    private String rankingDate;
}
