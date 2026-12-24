package com.wemakeprice.escrow.common.dto.cart;

import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.escrow.common.dto.prod.OptionSel;
import io.swagger.annotations.Api;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "장바구니수정조회결과")
public class JsonOptionResponse extends BaseModel {
   private List<String> optTitles;
   private int depth;
   private List<Cart> cartList;
   private OptionSel optionSel;
}
