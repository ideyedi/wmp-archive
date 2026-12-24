package com.wemakeprice.escrow.common.dto.realtime.cjoshop;

import lombok.Data;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name="OPTION_INFO")
public class CJOShopStockRemainInfoOptionInfo {
    @XmlElement(name="NAME")
    private String name;
    @XmlElement(name="VALUE")
    private String value;
    @XmlElement(name="REMAIN_YN")
    private String remainYn;
    @XmlElement(name="GOODS_QTY")
    private String goodsQty;
    @XmlElement(name="STOCK_NO")
    private String stockNo;
}
