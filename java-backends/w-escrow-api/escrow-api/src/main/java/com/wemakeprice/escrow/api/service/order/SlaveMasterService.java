package com.wemakeprice.escrow.api.service.order;

import com.wemakeprice.escrow.api.mapper.order.CardFreeInterestMapper;
import com.wemakeprice.escrow.api.mapper.order.OrderSelectSlaveMapper;
import com.wemakeprice.escrow.common.dto.admin.CardFreeInterest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Slave 조회후 오류발생시 Master 조회 서비스
 * - 조회결과 반드시 반환되는경우, Slave 조회후 값이 없을경우 한번더 Master 조회하도록 한다.
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class SlaveMasterService {

    private final OrderSelectSlaveMapper orderSelectSlaveMapper;
    private final CardFreeInterestMapper cardFreeInterestMapper;


    /**
     * 카드사 무이자 할부개월수
     */
    public List<CardFreeInterest> getCardFreeInterest(String regDate, String userAgentType) {

        List<CardFreeInterest> cardFreeInterestList;
        try {
            cardFreeInterestList = orderSelectSlaveMapper.selectCardFreeInterest(regDate, userAgentType);
        } catch (Exception e) {
            log.info("[SlaveMasterService] selectCardFreeInterest slave error", e);
            cardFreeInterestList = cardFreeInterestMapper.selectCardFreeInterest(regDate, userAgentType);
        }

        return cardFreeInterestList;
    }

    /**
     * 특정 카드사 무이자할부개월수 조회
     */
    public CardFreeInterest getAppointCardFreeInterest(String regDate, String methodCd) {

        CardFreeInterest cardFreeInterest;
        try {
            cardFreeInterest = orderSelectSlaveMapper.selectAppointCardFreeInterest(regDate, methodCd);
        } catch (Exception e) {
            log.info("[SlaveMasterService] selectAppointCardFreeInterest slave error", e);
            cardFreeInterest = cardFreeInterestMapper.selectAppointCardFreeInterest(regDate, methodCd);
        }

        return cardFreeInterest;
    }

    /**
     * 신용카드 전체 무이자 할부 개월수 조회
     */
    public List<CardFreeInterest> getAllCardFreeInterest(String regDate) {

        List<CardFreeInterest> cardFreeInterestList;
        try {
            cardFreeInterestList = orderSelectSlaveMapper.selectAllCardFreeInterest(regDate);
        } catch (Exception e) {
            log.info("[SlaveMasterService] getAllCardFreeInterest slave error", e);
            cardFreeInterestList = cardFreeInterestMapper.selectAllCardFreeInterest(regDate);
        }

        return cardFreeInterestList;
    }
}
