package com.wemakeprice.order.api.v1.ordersheet.product;

import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.order.adaptor.v1.ordersheet.OrderReferrerPage;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.UserClassifyType;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class OrderSheetCartProduct {
    //request
    private long mid;
    private long cartNo;
    private OrderReferrerPage orderReferrerPage;

    //user
    private boolean isAdult;
    private Integer userType;
    private boolean businessMember;
    private UserClassifyType userClassifyType;
    private String baseShipAddr1;
    private String baseShipRoadNmAddr1;
    private String baseShipZipcode;

    public User getUser() {
        User user = new User();
        user.setMid(mid);
        user.setIsAdult(isAdult);
        user.setBusinessMember(businessMember ? "Y" : "N");
        user.setUserClassify(userClassifyType.getCode());
        user.setBaseShipAddr1(baseShipAddr1);
        user.setBaseShipRoadNmAddr1(baseShipRoadNmAddr1);
        user.setBaseShipZipcode(baseShipZipcode);
        user.setUserType(userType);
        return user;
    }

    //db, 외부 api
    private List<Prod> prodList;
    private List<CartShipPolicyNo> rtnCartList;
    private PurchaseProdType purchaseProdType;
    private List<Cart> rtnProdOptionList;
}
