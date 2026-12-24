package com.wemakeprice.order.product;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum BundleKindType {
    PRODUCT("PRD"), BUNDLE("BND");

    private String code;

    public boolean isEqual(String bundleKindCode) {
        return code.equals(bundleKindCode);
    }
}
