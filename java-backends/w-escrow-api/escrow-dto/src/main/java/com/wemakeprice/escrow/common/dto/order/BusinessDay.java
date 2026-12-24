package com.wemakeprice.escrow.common.dto.order;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BusinessDay {
    private String businessDay;
    private String holidayYn;
    private String nonDeliveryYn;
    private String nonSettleYn;
}
