package com.wemakeprice.escrow.common.dto.review;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class ReviewValidResponseError {
    private int code;
    private String detail;
}
