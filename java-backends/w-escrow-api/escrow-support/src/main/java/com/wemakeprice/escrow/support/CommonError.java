package com.wemakeprice.escrow.support;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class CommonError {
    private String status;
    private String code;
    private String title;
    private String detail;
}
