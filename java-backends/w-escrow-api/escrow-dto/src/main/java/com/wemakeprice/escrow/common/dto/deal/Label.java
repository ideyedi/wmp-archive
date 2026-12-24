package com.wemakeprice.escrow.common.dto.deal;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Setter
@Getter
public class Label {

    private String labelNm; // 라벨명
    private String dispType; // 라벨유형
    private String imgUrl; // 라벨 Url
}
