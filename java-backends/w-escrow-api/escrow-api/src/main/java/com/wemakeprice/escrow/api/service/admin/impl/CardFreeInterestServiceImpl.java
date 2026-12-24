package com.wemakeprice.escrow.api.service.admin.impl;

import com.wemakeprice.escrow.api.service.admin.CardFreeInterestService;
import com.wemakeprice.escrow.api.service.order.SlaveMasterService;
import com.wemakeprice.escrow.common.dto.admin.CardFreeInterest;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.web.client.header.UserAgentType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 무이자할부 관련
 */
@Service("CardFreeInterestService")
@Slf4j
public class CardFreeInterestServiceImpl implements CardFreeInterestService {

    @Autowired
    private SlaveMasterService slaveMasterService;

    /**
     * 카드사 무이자 할부개월수
     */
    @Override
    public List<CardFreeInterest> selectCardFreeInterest(String regDate, UserAgentType userAgentType) throws Exception {
        String cardUserAgentType;

        switch (userAgentType) {
            case APP:
                cardUserAgentType = UserAgentType.APP.name();
                break;
            case MWEB:
                cardUserAgentType = UserAgentType.MWEB.name();
                break;
            default:
                cardUserAgentType = UserAgentType.PC.name();
                break;
        }

        log.debug(cardUserAgentType);

        if ("".equals(EscrowStringUtils.NVL(regDate))) {
            regDate = DateTimeUtils.getCurrentYyyymm()+"01";
        }
        List<CardFreeInterest> cardFreeInterestList = slaveMasterService.getCardFreeInterest(regDate,cardUserAgentType);

        return cardFreeInterestList;
    }


    /**
     *  특정 카드사 무이자할부개월수 조회
     * @param methodCd
     * @return
     * @throws Exception
     */
    @Override
    public CardFreeInterest selectAppointCardFreeInterest(String methodCd) throws Exception {
        return slaveMasterService.getAppointCardFreeInterest(DateTimeUtils.getCurrentYyyymm()+"01", methodCd);
    }
}