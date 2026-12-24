package com.wemakeprice.escrow.common.dto.deal;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Setter
@Getter
public class Store {

    private String name; // 스토어명
    private String id; // 스토어 id
    private String type; // 스토어 타입
    private StoreLink link; // 링크 스펙
}
