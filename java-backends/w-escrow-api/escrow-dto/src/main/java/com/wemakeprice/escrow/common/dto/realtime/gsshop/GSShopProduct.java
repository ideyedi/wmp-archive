package com.wemakeprice.escrow.common.dto.realtime.gsshop;

import io.swagger.annotations.ApiModelProperty;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@ToString
@Getter
@Setter
@NoArgsConstructor
public class GSShopProduct {

    @ApiModelProperty(name = "상품 Element")
    private List<GSShopProd> product;

    @ApiModelProperty(name = "결과코드")
    private String resultCode; // 200 : 성공, 500 : 서버오류발생, -1 : 서버점검
    @ApiModelProperty(name = "결과메세지")
    private String resultMessage;

    private GSShopProduct(List<GSShopProd> gsShopProdList) {
        this.product = gsShopProdList;
    }

    public static GSShopProduct create(List<GSShopProd> gsShopProdList) {
        return new GSShopProduct(gsShopProdList);
    }
}
