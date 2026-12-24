package com.wemakeprice.escrow.common.dto.realtime.cjoshop;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@Getter
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name="OPTION_INFO")
public class CJOShopOderInfoOptionInfo {

    @XmlElement(name="NAME")
    private String name;
    @XmlElement(name="VALUE")
    private String value;
    @XmlElement(name="PRICE")
    private String price;
    @XmlElement(name="QTY")
    private String qty;
    @XmlElement(name="STOCK_NO")
    private String stockNo;

    @Builder
    public CJOShopOderInfoOptionInfo(String name, String value, String price, String qty, String stockNo) {
        this.name = name;
        this.value = value;
        this.price = price;
        this.qty = qty;
        this.stockNo = stockNo;
    }
}
