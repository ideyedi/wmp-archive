package com.wemakeprice.escrow.common.dto.order;

import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.order.production.PurchaseMart;
import com.wemakeprice.green.web.client.header.WmpAppName;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.ObjectUtils;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@AllArgsConstructor
public enum AppPlatform {

    NONAPP(null,0,Purchase.OrderType.NORMAL.name(),true),
    WMP(WmpAppName.WE_MAKE_PRICE, 1,Purchase.OrderType.NORMAL.name(),true),
    WSTYLE(WmpAppName.W_Style, 3,Purchase.OrderType.WST.name(),false),
    WFRESH(WmpAppName.W_Fresh, 4,Purchase.OrderType.WFS.name(),true),
    WHOMES(WmpAppName.W_Homes, 5,Purchase.OrderType.WHS.name(),true)
    ;

    @Getter
    private String appName;
    @Getter
    private int decideReviewAppKind;
    private String orderType;
    private boolean hasMart;

    public static final Map<String, AppPlatform> APP_NAME_MAPS = Arrays.stream(AppPlatform.values())
            .filter(v -> StringUtils.isNotEmpty(v.getAppName()))
            .collect(Collectors.toMap(AppPlatform::getAppName, Function.identity()));

    public boolean isWStyleAppRequest(){
        return this == AppPlatform.WSTYLE;

    }
    public Cart.CartType decideCartType(String branchId) {
        if(this == AppPlatform.WSTYLE) return  Cart.CartType.WST;
        return StringUtils.isNotBlank(branchId)? Cart.CartType.MART : Cart.CartType.NORMAL;
    }

    public String getSaveDBAppName(){
        return this == WMP? Constants.ORDER_SHROT_APP_NM_WMP : this.getAppName();
    }

    public String getOrderType(PurchaseMart purchaseMart){
        String branchId = purchaseMart.getBranchId();

        if(this.hasMart && !ObjectUtils.isEmpty(branchId)){
            return Purchase.OrderType.MART.name();
        }else {
            return this.orderType;
        }
    }
}
