package com.wemakeprice.escrow.common.dto.order;

import com.wemakeprice.escrow.common.dto.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by shin on 2017. 6. 1..
 */
@Data
@EqualsAndHashCode(callSuper=false)
public class CardFree extends BaseModel {
    private String methodCd;

}
