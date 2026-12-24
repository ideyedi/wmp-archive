package com.wemakeprice.escrow.support.dto;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PurchaseResponse {
    private String returnCode = "0";
    private String returnMsg;
    private String returnKey;
    private int returnCnt;
}
