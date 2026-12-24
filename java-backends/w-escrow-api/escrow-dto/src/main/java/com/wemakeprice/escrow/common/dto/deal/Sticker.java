package com.wemakeprice.escrow.common.dto.deal;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Setter
@Getter
public class Sticker {

    private Position position1; // 1번영역 이미지
    private Position position2; // 2번영역 이미지
    private Position position3; // 3번영역 이미지
    private Position position4; // 4번영역 이미지


    @ToString
    @Setter
    @Getter
    public static class Position {
        private String stickerNm; // 스티커 이름
        private String squareImgUrl; // 상품이미지가 정사격형 일경우의 스티커 url
        private String wideImgUrl; // 상품이미지가 와이드형 일경우의 스티커 url
    }
}
