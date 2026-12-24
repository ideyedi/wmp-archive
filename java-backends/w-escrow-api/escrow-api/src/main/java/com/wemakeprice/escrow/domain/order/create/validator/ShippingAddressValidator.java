package com.wemakeprice.escrow.domain.order.create.validator;

import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.escrow.support.address.Address;
import com.wemakeprice.escrow.support.address.AddressAdaptor;
import com.wemakeprice.escrow.support.address.SearchAddressRequest;
import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.util.WmpUserDeviceParserUtils;
import com.wemakeprice.green.web.client.header.UserDeviceInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class ShippingAddressValidator {

    private final AddressAdaptor addressAdaptor;

    public void validate(OrderRequest request) {
        PurchaseProdType purchaseProdType = request.getPurchaseProdType();
        if (purchaseProdType.isContainLocalProd() || purchaseProdType.isContainTicket()) {
            return;
        }

        ShippingAddress shippingAddress = request.getShippingAddress();

        ShippingAddressValidation addrValidation = ShippingAddressValidation.builder()
                .address(shippingAddress.getAddr1())
                .zipcode(shippingAddress.getZipcode()).build();

        ShippingAddressValidation roadAddrValidation = ShippingAddressValidation.builder()
                .address(shippingAddress.getRoadAddr1())
                .zipcode(shippingAddress.getZipcode()).build();

        if (addrValidation.isTarget() && roadAddrValidation.isTarget()) {
            if (invalidAddress(addrValidation.getZipcode(), addrValidation.getAddress())
                    || invalidAddress(roadAddrValidation.getZipcode(), roadAddrValidation.getAddress())) {
                log.warn("ShippingAddressValidator invalidAddress:[{}]{},{}", shippingAddress.getZipcode(), shippingAddress.getAddr1(), shippingAddress.getRoadAddr1());
            }
        }
    }

    private boolean invalidAddress(String zipcode, String address) {
        try {
            List<Address> addressList = getAddress(address);
            if (addressList.isEmpty()) {
                return false;
            }
            return addressList.stream().noneMatch(p -> zipcode.equals(p.getZipcode()));
        } catch (Exception e) {
            log.warn("ShippingAddressValidator searchAddress:[{}]{},{}", zipcode, address, e.getMessage());
            return false;
        }
    }

    private List<Address> getAddress(String address) throws IOException {
        UserDeviceInfo userDeviceInfo = WmpUserDeviceParserUtils.parse(WmpHeaders.getUserAgent());
        SearchAddressRequest request = SearchAddressRequest.builder().index(1).pageSize(30).userDeviceInfo(userDeviceInfo).query(address).build();
        return addressAdaptor.searchAddress(request).getList();
    }
}
