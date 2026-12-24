package com.wemakeprice.order.adaptor.v1.ordersheet.wpay;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class WPayInstallments {
    /**
     * 금융사  코드 ex) CCLG
     */
    private String payCd;
    /**
     * 할부 최소 금액
     */
    private long installmentMinAt;
    private List<WPayInstallmentsDetail> externalInstallmentsDetailList;
}
