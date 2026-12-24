package com.wemakeprice.escrow.common.dto.pg.free;

import lombok.Data;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * Created by we on 2017- 8- 28.
 */
@Data
@XmlRootElement(name="CardInfo")
@XmlAccessorType(XmlAccessType.FIELD)
public class CardInfo {

    @XmlElement(name="CardCode")
    private String cardCode;
    @XmlElement(name="CardName")
    private String cardName;
    @XmlElement(name="CardType")
    private String cardType;
    @XmlElement(name="CardEvent")
    private String cardEvent;

}
