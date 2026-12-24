package com.wemakeprice.escrow.common.dto.deal;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Setter
@Getter
public class StoreLink {

    private String label;
    private String type;
    private String value; // url
    private String imgUrl; // 로고 이미지 URL
    private String imgAlt; // 로고 이미지 대체 문자열
    private int imgWidth; // 로고 이미지 너비
    private int imgHeight; // 로고 이미지 높이
}
