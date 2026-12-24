package com.wemakeprice.escrow.common.dto.realtime.cjoshop;

import lombok.Data;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlRootElement;
import java.util.List;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name="STOCK_REMAIN_INFO")
public class CJOShopStockRemainInfo {

    @XmlElement(name="PRODUCT")
    private CJOShopStockRemainInfoProduct cjoShopStockRemainInfoProduct;

    @XmlElementWrapper(name="ORDER_OPTION")
    @XmlElement(name="OPTION_INFO")
    private List<CJOShopStockRemainInfoOptionInfo> cjoShopStockRemainInfoOptionInfo;
}
