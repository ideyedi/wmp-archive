package com.wemakeprice.escrow.api.config.db.handler;

import com.wemakeprice.green.crypto.CryptoService;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.type.Alias;

@Alias("EmailCryptoTypeHandler")
@RequiredArgsConstructor
public class EmailCryptoTypeHandler extends AbstractCryptoTypeHandler<String> {

    private final CryptoService cryptoService;

    @Override
    protected String encryptParameter(String parameter) {
        return cryptoService.encryptEmail(parameter);
    }

    @Override
    protected String decryptResult(String result) {
        return cryptoService.decryptEmail(result);
    }
}
