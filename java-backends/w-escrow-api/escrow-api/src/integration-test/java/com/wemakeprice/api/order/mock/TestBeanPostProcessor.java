package com.wemakeprice.api.order.mock;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TestBeanPostProcessor implements BeanPostProcessor {

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        if ("wmpPartnerApiClient".equals(beanName)) {
            return new MockWmpPartnerApiClient();
        }

        if ("orderPointLogic".equals(beanName)) {
            return new MockOrderPointLogic();
        }

        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        return bean;
    }
}
