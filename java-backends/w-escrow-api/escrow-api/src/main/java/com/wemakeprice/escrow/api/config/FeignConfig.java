package com.wemakeprice.escrow.api.config;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.xml.Jaxb2RootElementHttpMessageConverter;

@Configuration
public class FeignConfig {

    /**
     * Custom Xml HttpMessageConverter for CJO_SHOP
     */
    @Bean
    public Jaxb2RootElementHttpMessageConverter customXmlMessageConverter() {
        List<MediaType> supportedMediaType = new ArrayList<>();
        supportedMediaType.add(new MediaType("text", "html", Charset.defaultCharset()));

        Jaxb2RootElementHttpMessageConverter customXmlMessageConverter = new Jaxb2RootElementHttpMessageConverter();
        customXmlMessageConverter.setSupportedMediaTypes(supportedMediaType);

        return customXmlMessageConverter;
    }
}
