package com.wemakeprice.escrow.api.config;

import com.wemakeprice.green.crypto.CryptoService;
import com.wemakeprice.green.crypto.CryptoServiceImpl;

import com.wemakeprice.green.crypto.CryptoUserService;
import com.wemakeprice.green.crypto.CryptoUserServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CryptoConfig {

    @Bean
    public CryptoService getCryptoService() {
        return new CryptoServiceImpl();
    }

    @Bean
    public CryptoUserService getCryptoUserService() {
        return new CryptoUserServiceImpl();
    }
}
