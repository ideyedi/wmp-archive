package com.wemakeprice.escrow.common.dto.order;

import com.wemakeprice.escrow.common.dto.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * Created by shin on 2017. 6. 1..
 */
@Data
@EqualsAndHashCode(callSuper=false)
public class OrderMethodList extends BaseModel {

    private List<OrderMethod> cardList;
    private List<OrderMethod> vbankList;
    private List<OrderMethod> phoneList;
    private List<OrderMethod> easyList;
    private boolean rbank;

}
