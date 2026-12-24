package com.wemakeprice.escrow.common.dto.ad;

import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Setter
@Getter
public class AdvertisementAttr {

    private String apt; // 광고 상품의 ad_product_type
    private String addId; // 광고 상품의 add_id
}
