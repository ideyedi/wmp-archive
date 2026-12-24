package com.wemakeprice.escrow.common.dto.prod;

import lombok.Data;
import org.springframework.util.ObjectUtils;

import java.util.List;

@Data
public class OptionParam { // 주문대상 상품 조회
    private String dataBaseType;            // 조회대상 DB(MASTER, SLAVE)
    private String userType;                // 회원타입(MEMBER:회원,NONMEMBER:비회원)
    private List<OptionProd> prods;    // 상품정보
    public String getDataBaseType() {
        return ObjectUtils.isEmpty(dataBaseType) ? "SLAVE" : dataBaseType;
    }
    public String getUserType() {
        return ObjectUtils.isEmpty(userType) ? "MEMBER" : userType;
    }
}