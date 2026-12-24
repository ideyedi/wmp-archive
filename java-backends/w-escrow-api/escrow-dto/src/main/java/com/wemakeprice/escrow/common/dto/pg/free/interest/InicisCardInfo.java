package com.wemakeprice.escrow.common.dto.pg.free.interest;

import com.wemakeprice.escrow.common.dto.pg.free.CardInfo;
import lombok.Data;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import java.util.List;

/**
 * Created by we on 2017- 8- 28.
 */
@Data
@XmlRootElement(name = "wemake0003")
@XmlAccessorType(XmlAccessType.FIELD)
public class InicisCardInfo {
    @XmlElement(name="CardInfo")
    private List<CardInfo> cardInfo;
}
