package com.wemakeprice.api.order.helper.create.fixture;

import com.wemakeprice.escrow.common.dto.admin.PgKind;
import com.wemakeprice.escrow.common.dto.pg.PgSetAuth;

public class PgSetAuthFixture {
    /**
     * 결제 인증 정보 - 신용카드
     *
     * @return
     */
    public static PgSetAuth successAtInicis() {
        PgSetAuth pgSetAuth = new PgSetAuth();
        pgSetAuth.setResultCode("0000");
        pgSetAuth.setPgKind(PgKind.INICIS);
        pgSetAuth.setPgMid("wmptest000");
        pgSetAuth.setAuthToken("token");
        pgSetAuth.setAuthUrl("https://stgstdpay.inicis.com/api/payAuth");
        pgSetAuth.setNetCancelUrl("https://stgstdpay.inicis.com/api/netCancel");
        pgSetAuth.setCheckAckUrl("https://stgstdpay.inicis.com/api/checkAck");

        // mock 데이터
        pgSetAuth.setPgOid("t20031266356769");
        pgSetAuth.setEtc1("test");
        return pgSetAuth;
    }

    /**
     * 결제 인증 정보 - 휴대폰 결제 - KT
     *
     * @return
     */
    public static PgSetAuth successAtKICC() {
        PgSetAuth pgSetAuth = new PgSetAuth();
        pgSetAuth.setResultCode("0000");
        pgSetAuth.setPgKind(PgKind.KICC);
        pgSetAuth.setPgMid("T0009567");
        pgSetAuth.setCno("20031214112350769326");
        pgSetAuth.setPgOid("t20031250911119");
        pgSetAuth.setParentMethodCd("31");  //todo : 쌩뚱맞게 31이 넘어온다.. 확인해볼것
        pgSetAuth.setMobileCd("KTF");
        pgSetAuth.setMobileNo("01012356793");
        pgSetAuth.setAuthId("XXXXXXXXXX");
        pgSetAuth.setClientVersion("N8");
        pgSetAuth.setEtc1("asd13asdatq3rag345r"); //mock
        return pgSetAuth;
    }
}
