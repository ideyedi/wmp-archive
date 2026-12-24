package com.wemakeprice.escrow.api.config.logging;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Slf4j
@Component
public class MdcInterceptor extends HandlerInterceptorAdapter {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        for (MdcLog mdcLog : MdcLog.getValues()) {
            MDC.put(mdcLog.getLogKey(), mdcLog.getValue(request));
        }

        log.debug("MDC PUT");
        return super.preHandle(request, response, handler);
    }
}

