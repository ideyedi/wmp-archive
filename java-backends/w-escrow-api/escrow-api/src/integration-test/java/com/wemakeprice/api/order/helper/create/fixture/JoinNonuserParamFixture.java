package com.wemakeprice.api.order.helper.create.fixture;

import com.wemakeprice.escrow.common.dto.order.JoinNonuserParam;

public class JoinNonuserParamFixture {
    public static JoinNonuserParam joinedUser() {
        JoinNonuserParam result = new JoinNonuserParam();
        result.setUserStatus("N");
        result.setRealNameCertificateType(0);
        return result;
    }
}
