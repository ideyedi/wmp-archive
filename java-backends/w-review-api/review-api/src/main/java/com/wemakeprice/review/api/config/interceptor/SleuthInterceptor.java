package com.wemakeprice.review.api.config.interceptor;

import brave.Tracer;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class SleuthInterceptor extends HandlerInterceptorAdapter {

    private Tracer tracer;

    public SleuthInterceptor(Tracer tracer) {
        this.tracer = tracer;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 뭔가 하려다가 id만 얻고 stub 메소드에 넘기고 끝냄. 불필요하다 판단
//        String traceId = Span.idToHex(tracer.getCurrentSpan().getTraceId());
//        String spanId = Span.idToHex(tracer.getCurrentSpan().getSpanId());
//
//        sleuthTraceGuidVoidCall(traceId);
//        sleuthSpanGuidVoidCall(spanId);

        return super.preHandle(request, response, handler);
    }

    private void sleuthTraceGuidVoidCall(String traceId) {
    }

    private void sleuthSpanGuidVoidCall(String spanId) {
    }
}
