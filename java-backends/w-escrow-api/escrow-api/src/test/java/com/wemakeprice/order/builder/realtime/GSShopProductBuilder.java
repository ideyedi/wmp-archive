package com.wemakeprice.order.builder.realtime;

import com.wemakeprice.escrow.common.dto.realtime.gsshop.GSShopProd;
import com.wemakeprice.escrow.common.dto.realtime.gsshop.GSShopProduct;
import lombok.Getter;
import lombok.Setter;
import org.assertj.core.util.Lists;

import java.util.List;

@Getter
@Setter
public class GSShopProductBuilder {
    private List<GSShopProd> product;
    private String resultMessage = "처리완료";
    private String resultCode = "200"; // 200 : 성공, 500 : 서버오류발생, -1 : 서버점검

    public static GSShopProductBuilder aGSShopProductBuilder() {
        return new GSShopProductBuilder();
    }

    public GSShopProductBuilder withGSShopProds(GSShopProd... gsShopProds) {
        this.product = Lists.newArrayList(gsShopProds);
        return this;
    }

    public GSShopProductBuilder withdWithResultCode(String resultCode) {
        this.resultCode = resultCode;
        return this;
    }

    public GSShopProduct build() {
        GSShopProduct gsShopProduct = GSShopProduct.create(product);
        gsShopProduct.setResultCode(resultCode);
        gsShopProduct.setResultMessage(resultMessage);
        return gsShopProduct;
    }
}
