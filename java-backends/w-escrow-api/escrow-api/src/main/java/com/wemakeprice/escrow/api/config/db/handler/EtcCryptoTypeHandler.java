package com.wemakeprice.escrow.api.config.db.handler;

import com.wemakeprice.green.crypto.CryptoService;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.type.Alias;

@Alias("EtcCryptoTypeHandler")
@RequiredArgsConstructor
public class EtcCryptoTypeHandler extends AbstractCryptoTypeHandler<String> {

    private final CryptoService cryptoService;

    @Override
    protected String encryptParameter(String parameter) {
        return cryptoService.encryptEtc(parameter);
    }

    @Override
    protected String decryptResult(String result) {
        return cryptoService.decryptEtc(result);
    }
}
