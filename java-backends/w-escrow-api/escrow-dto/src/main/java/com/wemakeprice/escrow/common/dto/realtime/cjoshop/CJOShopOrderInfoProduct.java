package com.wemakeprice.escrow.common.dto.realtime.cjoshop;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlRootElement;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@Getter
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name="PRODUCT")
public class CJOShopOrderInfoProduct {

    @XmlAttribute(name="NO")
    private String no;
    @XmlAttribute(name="GD_NO")
    private String gdNo;
    @XmlAttribute(name="ORDER_QTY")
    private String orderQty;
    @XmlAttribute(name="PRICE")
    private String price;

    @Builder
    public CJOShopOrderInfoProduct(String no, String gdNo, String orderQty, String price) {
        this.no = no;
        this.gdNo = gdNo;
        this.orderQty = orderQty;
        this.price = price;
    }
}
