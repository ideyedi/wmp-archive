package com.wemakeprice.escrow.api.mapper.order;


import com.wemakeprice.escrow.api.config.db.annotation.EscrowSlaveConnection;
import com.wemakeprice.escrow.common.dto.admin.CardFreeInterest;
import com.wemakeprice.escrow.common.dto.payment.MemberCashReceipt;
import com.wemakeprice.escrow.common.dto.payment.RecentlyMemberMethod;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Order Slave Mapper
 */
@EscrowSlaveConnection
public interface OrderSelectSlaveMapper {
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
     * 회원현금영수증 정보 조회
     * @param mid
     * @return
     */
    MemberCashReceipt selectSlaveMemberCashReceipt(long mid);

    /**
     * 최근결제수단 정보 조회
     * @param mid
     * @return
     */
    RecentlyMemberMethod selectSlaveRecentlyMemberMethod(long mid);

    /**
     * 신용카드 전체 무이자 할부 개월수 조회
     * @param regDate
     * @return
     */
    List<CardFreeInterest> selectAllCardFreeInterest(@Param("regDate") String regDate);
}
