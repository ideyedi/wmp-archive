package com.wemakeprice.escrow.common.dto.realtime.cjoshop;

import java.util.List;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlRootElement;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@Getter
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name="ORDERE_INFO")
public class CJOShopOrderInfo {

    @XmlElement(name="PRODUCT")
    private CJOShopOrderInfoProduct cjoShopOrderInfoProduct;

    @XmlElementWrapper(name="ORDER_OPTION")
    @XmlElement(name="OPTION_INFO")
    private List<CJOShopOderInfoOptionInfo> cjoShopOderInfoOptionInfo;

    private String partnerId;

    @Builder
    public CJOShopOrderInfo(CJOShopOrderInfoProduct cjoShopOrderInfoProduct, List<CJOShopOderInfoOptionInfo> cjoShopOderInfoOptionInfo, String partnerId) {
        this.cjoShopOrderInfoProduct = cjoShopOrderInfoProduct;
        this.cjoShopOderInfoOptionInfo = cjoShopOderInfoOptionInfo;
        this.partnerId = partnerId;
    }
}
