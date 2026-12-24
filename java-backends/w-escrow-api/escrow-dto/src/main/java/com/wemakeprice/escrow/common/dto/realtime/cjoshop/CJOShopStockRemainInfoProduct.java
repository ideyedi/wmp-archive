package com.wemakeprice.escrow.common.dto.realtime.cjoshop;

import lombok.Data;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlRootElement;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name="PRODUCT")
public class CJOShopStockRemainInfoProduct {
    @XmlAttribute(name="NO")
    private String no;
    @XmlAttribute(name="REMAIN_YN")
    private String remainYn;
    @XmlAttribute(name="GOODS_QTY")
    private String goodsQty;
}
