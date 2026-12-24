package com.wemakeprice.review.dto.model;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 라이브 구매후기 썸네일 정보
 *
 * @author jcpark
 */
@AllArgsConstructor
public enum LegacyThumbCode {

    PC_THUMB_60x60(1, 60, 60, "pc 용 썸네일 정보"),

    MOBILE_THUMB_260x260(2, 260, 260, "mobile 용 썸네일 정보"),

    PC_THUMB_180x180(3, 180, 180, "pc 용 썸네일 정보 2017-01-05 추가"),

    MOBILE_THUMB_450x450(4, 450, 450, "mobile 용 썸네일 정보 2017-01-05 추가");

    @Getter
    private Integer code;

    @Getter
    private Integer width;

    @Getter
    private Integer height;

    @Getter
    private String description;

    /**
     * ThumbCode enum 객체를 code 로 가져올 때 사용.
     */
    public static LegacyThumbCode getThumbCode(int code){
        LegacyThumbCode[] thumbCodes = LegacyThumbCode.values();
        for( LegacyThumbCode thumbCode : thumbCodes ){
            if (thumbCode.getCode() == code){
                return thumbCode;
            }
        }
        return null;
    }


}
