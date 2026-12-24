package com.wemakeprice.review.dto.model;

import lombok.Getter;
import lombok.Setter;

/**
 * 포인트 API 호출 시 사용하는 포인트 타입에 대한 enum
 */
public enum PointApiTypeCode {
    REVIEW(164, "구매후기 포인트 적립", 50, "A_00000302");

    /**
     * API 호출 시에 필요한 포인트 타입 Code
     */
    @Getter
    private int typeCode;

    /**
     * API 호출 시에 필요한 pointDetail 문구 정보.
     */
    @Getter
    private String pointDetail;

    /**
     * 적립할 포인트.
     */
    @Getter
    @Setter
    private int point;

    /**
     * 신규 포인트 시스템에서 사용되는 포인트 타입 Code CHAR(10).
     */
    @Getter
    private String typeCodeStr;

    PointApiTypeCode(int typeCode, String pointDetail, int point, String typeCodeStr){
        this.typeCode = typeCode;
        this.pointDetail = pointDetail;
        this.point = point;
        this.typeCodeStr = typeCodeStr;
    }
}
