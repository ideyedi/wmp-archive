package com.wemakeprice.escrow.common.dto.pg.free.interest;

import com.wemakeprice.escrow.common.dto.pg.free.CardInfo;
import lombok.Data;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import java.util.List;

@Data
@XmlRootElement(name = "T0009436")
@XmlAccessorType(XmlAccessType.FIELD)
public class KiccCardInfo {
    @XmlElement(name="CardInfo")
    private List<CardInfo> cardInfo;
}
