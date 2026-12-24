package com.wemakeprice.order.shipping;

import com.wemakeprice.escrow.api.mapper.order.ShippingMapper;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.green.crypto.CryptoService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ShippingAddressCreatorTest {

    @InjectMocks
    private ShippingAddressCreator creator;

    @Mock
    private CryptoService cryptoService;

    @Mock
    private ShippingMapper shippingMapper;

    @Test
    public void testCreate() {
        long mid = 1;
        ShippingAddress origin = new ShippingAddress();
        origin.setReceiverName("receiverName");
        origin.setZipcode("zipCode");
        origin.setAddr1("addr1");
        origin.setAddr2("addr2");
        origin.setRoadAddr1("road1");
        origin.setRoadAddr2("addr2");
        origin.setPhone("phone");
        origin.setMessage("message");

        given(cryptoService.encryptName(origin.getReceiverName())).willReturn("enc_name");
        given(cryptoService.encryptMobile(origin.getPhone())).willReturn("enc_phone");
        ShippingAddress result = creator.create(origin, mid);

        assertThat(result.getReceiverName()).isEqualTo("enc_name");
        assertThat(result.getZipcode()).isEqualTo(origin.getZipcode());
        assertThat(result.getAddr1()).isEqualTo(origin.getAddr1());
        assertThat(result.getAddr2()).isEqualTo(origin.getAddr2());
        assertThat(result.getRoadAddr1()).isEqualTo(origin.getRoadAddr1());
        assertThat(result.getRoadAddr2()).isEqualTo(origin.getAddr2());
        assertThat(result.getPhone()).isEqualTo("enc_phone");

        verify(shippingMapper).createShipAddress(result);
    }

    @Test
    public void testCreate_지번주소사용() {
        long mid = 1;
        ShippingAddress origin = new ShippingAddress();
        origin.setAddr1("addr1");
        origin.setAddr2("addr2");
        origin.setRoadAddr1("road1");
        origin.setRoadAddr2("road2");

        ShippingAddress result = creator.create(origin, mid);

        assertThat(result.getAddr1()).isEqualTo(origin.getAddr1());
        assertThat(result.getAddr2()).isEqualTo(origin.getAddr2());
        assertThat(result.getRoadAddr1()).isEqualTo(origin.getRoadAddr1());
        assertThat(result.getRoadAddr2()).isEqualTo(origin.getAddr2());
    }
}