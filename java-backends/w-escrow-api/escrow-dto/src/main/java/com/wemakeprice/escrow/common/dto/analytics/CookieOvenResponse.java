package com.wemakeprice.escrow.common.dto.analytics;

import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Getter
@Setter
public class CookieOvenResponse {

    private String code;
    private String message;
    private List<Integer> validProdNumbers;
}
