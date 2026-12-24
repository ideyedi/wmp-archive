package com.wemakeprice.order.adaptor.v1.ordersheet.wpay;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class WPayOrderSheetResponse {
    private String mid;
    private List<WPayRegistrableToken> registrableTokens;
    private List<WPayMyToken> myTokens;
    private List<WPayInstallments> installments;
}
