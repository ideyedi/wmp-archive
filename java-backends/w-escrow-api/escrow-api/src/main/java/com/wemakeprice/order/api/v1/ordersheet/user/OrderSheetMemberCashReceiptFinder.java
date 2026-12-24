package com.wemakeprice.order.api.v1.ordersheet.user;

import com.wemakeprice.escrow.api.mapper.order.OrderSelectSlaveMapper;
import com.wemakeprice.escrow.common.dto.payment.MemberCashReceipt;
import com.wemakeprice.green.crypto.CryptoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderSheetMemberCashReceiptFinder {

    private final OrderSelectSlaveMapper orderSelectSlaveMapper;
    private final CryptoService cryptoService;

    /**
     * 현금영수증 정보 조회
     *
     * @param mid
     * @return
     */
    public MemberCashReceipt findMemberCashReceipt(long mid) {
        try {
            return Optional.ofNullable(orderSelectSlaveMapper.selectSlaveMemberCashReceipt(mid))
                    .map(memberCashReceipt -> memberCashReceipt.decryptCashReceiptNoIfMobileType(cryptoService::decryptMobile))
                    .orElse(null);
        } catch (Exception e) {
            log.error("현금영수증 정보 조회 실패! mid : {}", mid, e);
            return null;
        }
    }
}