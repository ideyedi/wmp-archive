package com.wemakeprice.escrow.common.dto.deal;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Setter
@Getter
public class Category {

    private long lcateCode; // 대-카테고리 id
    private String lcateName; // 대-카테고리명
    private long mcateCode; // 중-카테고리 id
    private String mcateName; // 중-카테고리명
}
