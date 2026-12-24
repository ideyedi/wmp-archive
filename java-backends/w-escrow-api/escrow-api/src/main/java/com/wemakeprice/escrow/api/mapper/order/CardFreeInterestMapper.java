package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.admin.CardFreeInterest;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Created by we on 2017- 2- 14.
 */
@EscrowMasterConnection
public interface CardFreeInterestMapper {

    /**
     * 카드사 무이자 할부개월수
     * @param regDate
     * @return
     */
    List<CardFreeInterest> selectCardFreeInterest(@Param("regDate") String regDate, @Param("cardUserAgentType") String userAgentType);

    /**
     *  특정 카드사 무이자할부개월수 조회
     * @param methodCd
     * @return
     */
    CardFreeInterest selectAppointCardFreeInterest(@Param("regDate") String regDate, @Param("methodCd") String methodCd);

    /**
     * 신용카드 전체 무이자 할부 개월수 조회
     * @param regDate
     * @return
     */
    List<CardFreeInterest> selectAllCardFreeInterest(@Param("regDate") String regDate);
}
