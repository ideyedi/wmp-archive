package com.wemakeprice.order.shipping;

import com.wemakeprice.escrow.api.mapper.order.ShippingMapper;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.ship.ShipDoorAccess;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.crypto.CryptoService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;
import org.springframework.util.StringUtils;

import static com.wemakeprice.order.LogMarker.VALIDATION_FAIL;

@Slf4j
@AllArgsConstructor
@Component
public class ShippingAddressCreator {
    private CryptoService cryptoService;

    private ShippingMapper shippingMapper;

    ShippingAddress create(ShippingAddress origin, long mid) {
        ShippingAddress shippingAddress = new ShippingAddress();
        //받는사람성명 암호화
        shippingAddress.setReceiverName(cryptoService.encryptName(origin.getReceiverName()));
        shippingAddress.setZipcode(origin.getZipcode());
        shippingAddress.setAddr1(origin.getAddr1());
        shippingAddress.setAddr2(origin.getAddr2());
        shippingAddress.setRoadAddr1(origin.getRoadAddr1());
        shippingAddress.setRoadAddr2(getRoadAddr2(origin, mid));
        //받는사람 휴대폰번호 암호화
        shippingAddress.setPhone(cryptoService.encryptMobile(origin.getPhone()));
        shippingAddress.setMessage(origin.getFullMessage());
        shippingAddress.setMessageCd(getMessageCd(origin));
        shippingAddress.setSafetyNoUseYn(origin.getSafetyNoUseYn());
        shippingAddress.setRegDt(DateTimeUtils.getToday());
        shippingAddress.setChgDt(DateTimeUtils.getToday());
        shippingAddress.setChgId(String.valueOf(mid));

        ShipDoorAccess shipDoorAccess = ShipDoorAccess.find(origin.getDoorAccess());
        if (Objects.nonNull(shipDoorAccess)) {
            shippingAddress.setDoorAccess(shipDoorAccess.getCode());

            if (shipDoorAccess.isEnterExtra()) {
                shippingAddress.setDoorAccessExtra(origin.getDoorAccessExtra());
            }
        }

        shippingMapper.createShipAddress(shippingAddress);
        return shippingAddress;
    }

    String getRoadAddr2(ShippingAddress origin, long mid) {
        String roadAddr1 = origin.getRoadAddr1();
        String addr2 = origin.getAddr2();
        String roadAddr2 = origin.getRoadAddr2();

        // 도로명주소를 사용하면서 상세주소가 지번주소와 다른경우 지번주소의 상세주소를 도로명 상세주소에 설정.
        if (EscrowStringUtils.isNotEmpty(roadAddr1) && !addr2.equals(roadAddr2)) {
            log.info(VALIDATION_FAIL, ">>> 지번주소의 상세주소를 도로명 상세주소에 설정 - addr2 : {}, roadAddr2 : {}", addr2, roadAddr2);
            return addr2;
        }
        return roadAddr2;
    }

    private String getMessageCd(ShippingAddress origin) {
        // 배송요청 메시지 없이 희망배송일만 선택했을 경우 (직접입력과 동일한 코드 사용)
        if ("".equals(origin.getMessage()) && StringUtils.hasText(origin.getHopeDeliveryDate())) {
            return Constants.DIRECT_SHIP_MESSAGE_CD;
        }
        return origin.getMessageCd();
    }
}
