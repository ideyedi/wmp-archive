package com.wemakeprice.review.api.config.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Created by we on 2016. 7. 31..
 */
@Component
@Repository
public class ApiInterceptor extends HandlerInterceptorAdapter {
    private final Logger logger = LoggerFactory.getLogger(ApiInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response, Object handler) throws Exception {

        String queryString = StringUtils.isEmpty(request.getQueryString()) ? "" : "?" + request.getQueryString();

        if (request.getRequestURL().toString().indexOf("lbStatusCheck") == -1) {
            logger.info("requestInfo = <requestUri:{}>, <remoteAddr:{}>, <requestMethod:{}>, <Content-Type:{}>, <wmp-mid:{}>, <wmp-user-agent-type:{}>, <wmp-app-name:{}>, <User-Agent:{}>"
                    , request.getRequestURL().toString() + queryString
                    , getClientIP(request)
                    , request.getMethod()
                    , request.getContentType()
                    , request.getHeader("wmp-mid")
                    , request.getHeader("wmp-user-agent-type")
                    , request.getHeader("wmp-app-name")
                    , StringUtils.isEmpty(request.getHeader("wmp-user-agent")) ? request.getHeader("User-Agent") : request.getHeader("wmp-user-agent")
            );
        }
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request,
                           HttpServletResponse response, Object handler,
                           ModelAndView modelAndView) throws Exception {
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response, Object handler, Exception ex)
            throws Exception {
    }

    public static String getClientIP(HttpServletRequest request) {
        String ip = request.getHeader("X-FORWARDED-FOR");
        if (StringUtils.isEmpty(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (StringUtils.isEmpty(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");  // 웹로직일 경우
        }
        if (StringUtils.isEmpty(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

}
