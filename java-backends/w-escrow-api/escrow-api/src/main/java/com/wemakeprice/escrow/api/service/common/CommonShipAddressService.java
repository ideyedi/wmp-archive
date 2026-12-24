package com.wemakeprice.escrow.api.service.common;

import com.wemakeprice.escrow.common.dto.common.ShipAddressDto;
import com.wemakeprice.escrow.common.dto.common.ShipAddressResponse;

/**
 * 배송지 관련 서비스
 * Created by leehs on 2018. 7.12
 */
public interface CommonShipAddressService {
    ShipAddressResponse getShipAddresses(long mid);

    long createShipAddress(long mid, ShipAddressDto shipAddressDto);

    String getShipAreaType(long mid, String zipcode);
}


