package com.wemakeprice.escrow.api.core.exception.handler;

import com.wemakeprice.escrow.api.controller.toss.TossController;
import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.core.exception.TossOrderRequestRuntimeException;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.toss.response.TossResponse;
import com.wemakeprice.escrow.common.dto.toss.response.TossResponseData;
import com.wemakeprice.green.web.client.ResourceClientException;
import com.wemakeprice.order.LogMarker;
import com.wemakeprice.order.toss.creator.TossGetCartsResponseCreator;
import com.wemakeprice.order.toss.creator.TossOrderResponseCreator;
import com.wemakeprice.order.toss.creator.TossResponseCreator;
import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 200 : 비즈니스 오류
 * 400 : 파라미터 오류
 * 500 : 시스템 오류
 */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(basePackageClasses = TossController.class)
public class TossExceptionControllerAdvice {

    /**
     * Validation 체크시 발생
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<TossResponse<TossResponseData>> handleMethodArgumentNotValidException(HttpServletRequest request, MethodArgumentNotValidException e) {
        BindingResult bindingResult = e.getBindingResult();
        String message = bindingResult.getFieldError().getDefaultMessage();
        return this.createWarnResponseEntity(request, e, HttpStatus.BAD_REQUEST, message);
    }

    /**
     * Validation 체크시 발생
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<TossResponse<TossResponseData>> handleConstraintViolationException(HttpServletRequest request, ConstraintViolationException e) {
        return this.createWarnResponseEntity(request, e, HttpStatus.BAD_REQUEST);
    }

    /**
     * 헤더 누락시 발생
     */
    @ExceptionHandler(ServletRequestBindingException.class)
    public ResponseEntity<TossResponse<TossResponseData>> handleServletRequestBindingException(HttpServletRequest request, ServletRequestBindingException e) {
        return this.createWarnResponseEntity(request, e, HttpStatus.BAD_REQUEST);
    }

    /**
     * JSON 파싱 오류시 발생
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<TossResponse<TossResponseData>> handleHttpMessageNotReadableException(HttpServletRequest request, HttpMessageNotReadableException e) {
        return this.createWarnResponseEntity(request, e, HttpStatus.BAD_REQUEST, EscrowApiResult.PARAMETER_PARSE_FAIL.getMessage());
    }

    /**
     * 내부 통신 오류시 발생
     */
    @ExceptionHandler(ResourceClientException.class)
    public ResponseEntity<TossResponse<TossResponseData>> handleResourceClientException(HttpServletRequest request, ResourceClientException e) {
        return this.createWarnResponseEntity(request, e, HttpStatus.INTERNAL_SERVER_ERROR, EscrowApiResult.INTERNAL_SERVER_ERROR.getMessage());
    }

    /**
     * 장바구니 유효성 체크 오류시 발생
     */
    @ExceptionHandler(CartValidationException.class)
    public ResponseEntity<TossResponse<TossResponseData>> handleCartValidationException(HttpServletRequest request, CartValidationException e) {
        return this.createWarnResponseEntity(request, e, HttpStatus.OK);
    }

    /**
     * 장바구니 <> 주문서 생성 키 발급 비즈니스 오류시 발생
     */
    @ExceptionHandler(TossOrderRequestRuntimeException.class)
    public ResponseEntity<TossResponse<TossResponseData>> handleTossOrderRequestRuntimeException(HttpServletRequest request, TossOrderRequestRuntimeException e) {
        return this.createWarnResponseEntity(request, e, HttpStatus.OK);
    }

    /**
     * 기타 오류시 발생
     */
    @ExceptionHandler({ Exception.class, Throwable.class })
    public ResponseEntity<TossResponse<TossResponseData>> handleException(HttpServletRequest request, Exception e) {
        String xRequestId = request.getHeader(TossController.X_REQUEST_ID);
        log.error(LogMarker.HANDLER_LOG, "[TOSS][X-Request-Id={}] " + e.getClass().getSimpleName(), xRequestId, e);
        return this.createResponseEntity(request, e, HttpStatus.INTERNAL_SERVER_ERROR, EscrowApiResult.INTERNAL_SERVER_ERROR.getMessage());
    }

    private ResponseEntity<TossResponse<TossResponseData>> createWarnResponseEntity(HttpServletRequest request, Exception e, HttpStatus status) {
        return this.createWarnResponseEntity(request, e, status, e.getMessage());
    }

    private ResponseEntity<TossResponse<TossResponseData>> createWarnResponseEntity(HttpServletRequest request, Exception e, HttpStatus status, String message) {
        String xRequestId = request.getHeader(TossController.X_REQUEST_ID);
        log.warn(LogMarker.HANDLER_LOG, "[TOSS][X-Request-Id={}] " + e.getClass().getSimpleName(), xRequestId, e);
        return this.createResponseEntity(request, e, status, message);
    }

    private ResponseEntity<TossResponse<TossResponseData>> createResponseEntity(HttpServletRequest request, Exception e, HttpStatus status, String message) {
        TossResponseData data = this.createResponseFailData(e, message, request.getRequestURI());
        TossResponse<TossResponseData> response = TossResponseCreator.fail(message, data);
        return ResponseEntity.status(status).body(response);
    }

    private TossResponseData createResponseFailData(Exception e, String message, String requestUri) {
        if (e instanceof TossOrderRequestRuntimeException) {
            return ((TossOrderRequestRuntimeException) e).getData();
        }

        if ("/toss/v1/user/cart/get-carts".equals(requestUri)) {
            return TossGetCartsResponseCreator.empty();
        }

        return TossOrderResponseCreator.fail(message);
    }
}
