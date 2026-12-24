package com.wemakeprice.escrow.api.config.db.handler;

import com.wemakeprice.green.crypto.CryptoService;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.type.Alias;

@Alias("MobileCryptoTypeHandler")
@RequiredArgsConstructor
public class MobileCryptoTypeHandler extends AbstractCryptoTypeHandler<String> {

    private final CryptoService cryptoService;

    @Override
    protected String encryptParameter(String parameter) {
        return cryptoService.encryptMobile(parameter);
    }

    @Override
    protected String decryptResult(String result) {
        return cryptoService.decryptMobile(result);
    }
}
