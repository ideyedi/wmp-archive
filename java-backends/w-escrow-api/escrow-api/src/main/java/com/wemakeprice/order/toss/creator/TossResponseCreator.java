package com.wemakeprice.order.toss.creator;

import com.wemakeprice.escrow.common.dto.toss.response.TossResponse;
import com.wemakeprice.escrow.common.dto.toss.response.TossResponseData;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TossResponseCreator {

    public static TossResponse<TossResponseData> success(TossResponseData data) {
        return TossResponse.create("SUCCESS", null, data);
    }

    public static TossResponse<TossResponseData> fail(String message, TossResponseData data) {
        return TossResponse.create("FAIL", message, data);
    }
}
