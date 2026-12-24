package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
import com.wemakeprice.escrow.api.mapper.order.GiftMapper;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.prod.Gift;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.green.crypto.CryptoService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
public class GiftLogic {

    private final CryptoService cryptoService;
    private final GiftMapper giftMapper;

    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void createGift(Gift gift, Purchase purchase, ShippingAddress shippingAddress) {
        if (gift  == null) {
            return;
        }

        String shareKey = cryptoService.encryptEtc(String.valueOf(purchase.getMid()));
        LocalDateTime giftExpireDate = LocalDateTime.of(LocalDate.now().plusDays(5L), LocalTime.MAX);

        gift.setPurchaseNo(purchase.getPurchaseNo());
        gift.setShareKey(shareKey);
        gift.setGiftStatus("G1");
        gift.setReceiverNm(shippingAddress.getReceiverName());
        gift.setReceiveLimitDt(giftExpireDate.format(DateTimeFormatter.ofPattern(DateTimeUtils.LONG_DATE_TIME)));

        giftMapper.createGift(gift);
    }
}
