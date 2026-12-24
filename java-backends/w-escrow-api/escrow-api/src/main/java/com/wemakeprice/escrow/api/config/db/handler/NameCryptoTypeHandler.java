package com.wemakeprice.escrow.api.config.db.handler;

import com.wemakeprice.green.crypto.CryptoService;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.type.Alias;

@Alias("NameCryptoTypeHandler")
@RequiredArgsConstructor
public class NameCryptoTypeHandler extends AbstractCryptoTypeHandler<String> {

    private final CryptoService cryptoService;

    @Override
    protected String encryptParameter(String parameter) {
        return cryptoService.encryptName(parameter);
    }

    @Override
    protected String decryptResult(String result) {
        return cryptoService.decryptName(result);
    }
}
