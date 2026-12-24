package com.wemakeprice.escrow.api.core.exception.handler;

import static com.wemakeprice.order.LogMarker.HANDLER_LOG;
import static com.wemakeprice.order.LogMarker.REAL_TIME_STOCK_PRICE;

import com.fasterxml.jackson.core.JsonParseException;
import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.core.exception.ChatBotValidationException;
import com.wemakeprice.escrow.api.core.exception.CommonValidationException;
import com.wemakeprice.escrow.api.core.exception.EscrowApiRuntimeException;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.core.exception.RealTimeStockPriceError;
import com.wemakeprice.escrow.api.core.exception.RealTimeStockPriceException;
import com.wemakeprice.escrow.api.core.response.EscrowCartErrorResponse;
import com.wemakeprice.escrow.api.core.response.EscrowErrorResponse;
import com.wemakeprice.escrow.api.core.response.EscrowResult;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.util.DateParseException;
import com.wemakeprice.escrow.common.util.OrderUtils;
import com.wemakeprice.escrow.support.coupon.RemoteCouponBusinessException;
import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.util.WmpUriUtils;
import com.wemakeprice.green.util.WmpUserDeviceParserUtils;
import com.wemakeprice.green.web.client.ResourceClientException;
import com.wemakeprice.green.web.client.model.ResponseError;
import com.wemakeprice.green.web.client.model.ResponseErrorSource;
import com.wemakeprice.green.web.client.model.ResponseObject;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLIntegrityConstraintViolationException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.expression.ParseException;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.UnsatisfiedServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.NoHandlerFoundException;

@Slf4j
@Order
@RestControllerAdvice
public class ExceptionControllerAdvice {

    // 내부에서 발생한 에러 구분을 위해 meta 정보를 입력 - 입력내용 확인 필요
    @Value("${spring.application.name}")
    private String metaInformation;

    /**
     * RestTemplate 사용 시 예외를 처리하는 핸들러<p> <p/> 전달되는
     * Exception 의 type 에 따라 리턴되는 값이 변경된다. 세부내용은 하단의 내용을 참조한다. <p/>
     * <pre>
     * 1. RestClientResponseException 이 발생 할 경우
     *  - 리턴 : status, ResponseBody 그대로 전달
     *
     * 2. 기타 그외의 exception
     *  - 리턴 : status 만 변경(500), ResponseObject 를 전달
     *   * unknownHostException, IOException 등의 기타 Exception 처리
     *   * 에러 내용을 ResponseObject 로 담아 전달
     * </pre>
     */
    @ExceptionHandler(ResourceClientException.class)
    public HttpEntity<Object> handleResourceClientException(HttpServletRequest req, HttpServletResponse res, ResourceClientException ex) {

        Throwable cause = ex.getCause();
        /*
         * 1. RestClientResponseException 이 발생 할 경우
         * 리턴 : status, ResponseBody 그대로 전달
         */
        if (cause instanceof RestClientResponseException) {
            res.setStatus(ex.getHttpStatus());

            log.warn(HANDLER_LOG, "uri:{}, resourceUrl:{}, httpStatus:{}, getResponseBody:{}"
                , req.getRequestURI(), ex.getResourceUrl(), ex.getHttpStatus()
                , ((RestClientResponseException) cause).getResponseBodyAsString(), ex);

            /*
             * 2. 기타 그외의 exception
             * 리턴 : status 지정(500), 에러 내용은 ResponseObject로 담아 전달
             */
        } else {
            res.setStatus(500);
            ResponseObject<ResponseError> responseObject = this.setResponseObjectForException(req, ex, HttpStatus.INTERNAL_SERVER_ERROR, false);

            log.warn(HANDLER_LOG, "uri:{}, resourceUrl:{}, httpStatus:{}, getResponseObject:{}"
                , req.getRequestURI(), ex.getResourceUrl(), ex.getHttpStatus(), responseObject, ex);

            return new HttpEntity<>(responseObject, this.getDefaultHttpHeaders());
        }

        // 추후 해당부분 세부분석 필요
        return new HttpEntity<>(ex.getResponseBody(), this.getDefaultHttpHeaders());
    }

    /**
     * 404 error not found 예외처리<p>
     *
     * @param req HttpServletRequest
     * @return json 타입으로 return
     */
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ResponseObject<ResponseError>> handleNoHandlerFoundException(HttpServletRequest req, Exception ex) {
        log.info(HANDLER_LOG, "<uri:{}>, <RequestMethod:{}>, <HttpStatus:NOT_FOUND>", req.getRequestURI(), req.getMethod(), ex);

        ResponseObject<ResponseError> responseObject = this.setResponseObjectForException(req, ex, HttpStatus.NOT_FOUND, true);
        return new ResponseEntity<>(responseObject, this.getDefaultHttpHeaders(), HttpStatus.NOT_FOUND);
    }

    private HttpHeaders getDefaultHttpHeaders() {
        HttpHeaders httpHeaders = new HttpHeaders();
        MediaType mediaType = new MediaType(MediaType.APPLICATION_JSON_UTF8, StandardCharsets.UTF_8);
        httpHeaders.setContentType(mediaType);
        return httpHeaders;
    }

    /**
     * 에러 발생 시 리턴 할 ResponseObject 를 spec 에 맞춰 생성해주는 메소드<br> useMeta 의 경우 게이트웨이 내부에서 발생한 에러구분 플래그로
     * true 일 경우 meta 정보를 입력한다. <p/> {@code}
     * <pre>
     * ex) ResponseObject responseObject =
     *         setResponseObjectForException(req, ex, httpStatus, false);
     * </pre>
     * <p/> 이는 Client 내부 발생 에러인지, API 에서 발생한 에러인지 구분을 위한 용도로 useMeta 를 true 로 하게 되면,<br>
     * ResponseObject 의 하위 요소인 ResponseError 내에 메타 정보를 입력하여 구분할 수 있도록 하게 한다.
     */
    private ResponseObject<ResponseError> setResponseObjectForException(HttpServletRequest request, Exception ex, HttpStatus httpStatus, boolean useMeta) {
        ResponseErrorSource responseErrorSource = new ResponseErrorSource();
        responseErrorSource.setPointer(request.getRequestURI());

        // ResponseError 설정
        ResponseError responseError = new ResponseError();
        responseError.setStatus(httpStatus.toString());
        responseError.setSource(responseErrorSource);
        responseError.setTitle(ExceptionUtils.getMessage(ex));
        responseError.setDetail(ExceptionUtils.getStackTrace(ex));

        // 게이트웨이 내부에서 발생한 에러 구분을 위해 meta 정보를 입력
        if (useMeta) {
            responseError.setMeta(metaInformation);
        }

        // ResponseObject 설정
        ResponseObject<ResponseError> responseObject = new ResponseObject<>();
        responseObject.addError(responseError);

        return responseObject;
    }


    /*
     * System Error Response
     */

    @ExceptionHandler({DataIntegrityViolationException.class, SQLIntegrityConstraintViolationException.class})
    public ResponseEntity<EscrowErrorResponse<String>> handleConflictException(Exception e) {
        return this.systemErrorResponse(e, HttpStatus.CONFLICT);
    }

    @ExceptionHandler({InvalidKeyException.class, NoSuchAlgorithmException.class})
    public ResponseEntity<EscrowErrorResponse<String>> handleHashException(Exception e) {
        return this.systemErrorResponse(new Exception("Encrypt/Decrypt key is requested"), HttpStatus.LOCKED);
    }

    private ResponseEntity<EscrowErrorResponse<String>> systemErrorResponse(Exception e, HttpStatus status) {
        String message = this.getMessage(e);

        log.error(HANDLER_LOG, "system error ... ", e);

        return ResponseEntity
            .status(status)
            .contentType(MediaType.APPLICATION_JSON)
            .body(new EscrowErrorResponse<>(EscrowApiResult.SERVER_ERROR, message));
    }


    /*
     * Runtime Logical Error Response
     */

    @ExceptionHandler({Exception.class, Throwable.class})
    public ResponseEntity<EscrowErrorResponse<String>> handleAnyException(Exception e, HttpServletResponse response) {
        return this.runtimeLogicalErrorResponse(EscrowApiResult.INTERNAL_SERVER_ERROR, e, response);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<EscrowErrorResponse<String>> handleRunTimeException(RuntimeException e, HttpServletResponse response) {
        return this.runtimeLogicalErrorResponse(EscrowApiResult.RUNTIME_EXCEPTION_ERROR, e, response);
    }

    /**
     * 예외 발생시 slack message 전송 위해 메소드 분리
     */
    private ResponseEntity<EscrowErrorResponse<String>> runtimeLogicalErrorResponse(EscrowApiResult result, Exception e, HttpServletResponse response) {
        String message = this.getMessage(e);

        log.error(HANDLER_LOG, "runtimeLogicalErrorResponse... ", e);
        this.setErrorHeader(response, result.getResultCode(), result.getMessage());

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .contentType(MediaType.APPLICATION_JSON)
            .body(new EscrowErrorResponse<>(result, message));
    }


    /*
     * Logical Error Response
     */

    @ExceptionHandler({IOException.class, ParseException.class, JsonParseException.class})
    public ResponseEntity<EscrowErrorResponse<String>> handleParseException(Exception e, HttpServletResponse response) {
        return this.logicalErrorResponse(EscrowApiResult.PARAMETER_PARSE_FAIL, e, response);
    }

    @ExceptionHandler(UnsatisfiedServletRequestParameterException.class)
    public ResponseEntity<EscrowErrorResponse<String>> handleUnsatisfiedServletRequestParameterException(UnsatisfiedServletRequestParameterException e, HttpServletResponse response) {
        EscrowApiResult result = EscrowApiResult.INVALID_REQUEST_PARAMETER;
        return this.logicalErrorResponse(result, new InvalidRequestParameterException(result, e.getMessage()), response);
    }

    @ExceptionHandler(DateParseException.class)
    public ResponseEntity<EscrowErrorResponse<String>> handleDateParseException(DateParseException e, HttpServletResponse response) {
        EscrowApiResult result = EscrowApiResult.DATE_PARSE_FAIL;
        return this.logicalErrorResponse(result, new InvalidRequestParameterException(result, e.getMessage()), response);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<EscrowErrorResponse<String>> handleMissingServletRequestParameterException(MissingServletRequestParameterException e, HttpServletResponse response) {
        EscrowApiResult result = EscrowApiResult.INVALID_REQUEST_PARAMETER;
        return this.logicalErrorResponse(result, new InvalidRequestParameterException(result, e.getMessage()), response);
    }

    /**
     * 리턴 타입 변경시 cartLogicalErrorResponse 메소드도 수정 필요합니다.
     */
    private ResponseEntity<EscrowErrorResponse<String>> logicalErrorResponse(EscrowApiResult result, Exception e, HttpServletResponse response) {
        String message = this.getMessage(e);

        log.error(HANDLER_LOG, "logicalErrorResponse...", e);
        this.setErrorHeader(response, result.getResultCode(), result.getMessage());

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .contentType(MediaType.APPLICATION_JSON)
            .body(new EscrowErrorResponse<>(result, message));
    }


    /*
     * Invalid Logical Error Response
     */

    @ExceptionHandler(InvalidRequestParameterException.class)
    public ResponseEntity<EscrowResult> handleInvalidRequestParameterException(InvalidRequestParameterException e, HttpServletResponse response) {
        return this.invalidLogicalErrorResponse(e.getEscrowApiResult(), e, response);
    }

    @ExceptionHandler(InvocationTargetException.class)
    public ResponseEntity<EscrowResult> handleInvocationTargetException(InvocationTargetException e, HttpServletResponse response) {
        return this.invalidLogicalErrorResponse(EscrowApiResult.INVALID_REQUEST_PARAMETER, e, response);
    }

    @ExceptionHandler(RemoteCouponBusinessException.class)
    public ResponseEntity<EscrowResult> handleRemoteCouponBusinessException(RemoteCouponBusinessException e, HttpServletResponse response) {
        return this.invalidLogicalErrorResponse(EscrowApiResult.COUPON_BUSINESS_ERROR, e, response);
    }

    /**
     * 리턴 타입 변경시 cartLogicalErrorResponse 메소드도 수정 필요합니다.
     */
    private ResponseEntity<EscrowResult> invalidLogicalErrorResponse(EscrowApiResult result, Exception e, HttpServletResponse response) {
        String message = this.getMessage(e);

        log.info(HANDLER_LOG, "invalidLogicalErrorResponse...", e);
        this.setErrorHeader(response, result.getResultCode(), e.getMessage());

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .contentType(MediaType.APPLICATION_JSON)
            .body(EscrowResult.create(e.getMessage(), message, result.getResultCode()));
    }


    @ExceptionHandler(RealTimeStockPriceException.class)
    public ResponseEntity<EscrowResult> handleRealTimeStockPriceException(RealTimeStockPriceException rte, HttpServletResponse response) {
        RealTimeStockPriceError error = rte.getError();
        EscrowApiResult apiResult = error.getApiResult();
        Throwable cause = rte.getCause();

        this.setErrorHeader(response, apiResult.getResultCode(), apiResult.getMessage());

        try {
            switch (error) {
                case STOCK_SHORT:
                case PRICE_DIFFERENCE:
                    log.info(REAL_TIME_STOCK_PRICE, "{} > 파트너명=[{}], 파트너Id=[{}], 상품정보=[{}], 응답정보=[{}]"
                        , error.getLogMessage(), rte.getPartnerNm(), rte.getPartnerId(), rte.getRequest(), rte.getResponse());
                    break;

                case STOCK_TIMEOUT:
                case PRICE_TIMEOUT:
                    log.warn(REAL_TIME_STOCK_PRICE, "{} > 파트너명=[{}], 파트너Id=[{}], 상품정보=[{}]"
                        , error.getLogMessage(), rte.getPartnerNm(), rte.getPartnerId(), rte.getRequest());
                    break;

                case STOCK_ERROR_RESPONSE:
                case PRICE_ERROR_RESPONSE:
                    log.warn(REAL_TIME_STOCK_PRICE, "{} Response:: {} > 파트너명=[{}], 파트너Id=[{}], 상품정보=[{}], 오류응답=[{}]"
                        , error.getLogMessage(), rte.getResponse(), rte.getPartnerNm(), rte.getPartnerId(), rte.getRequest(), rte.getResponse());
                    break;

                default:
                    log.error(REAL_TIME_STOCK_PRICE, "{} > 파트너명=[{}], 파트너Id=[{}], 상품정보=[{}], 오류내용=[{}]"
                        , error.getLogMessage(), rte.getPartnerNm(), rte.getPartnerId(), rte.getRequest(), cause.getMessage(), cause);
                    break;
            }
        } catch (Exception e) {
            log.error(REAL_TIME_STOCK_PRICE, "실시간 재고체크 로깅 에러:: {}", e.getMessage(), e);
        }

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .contentType(MediaType.APPLICATION_JSON)
            .body(EscrowResult.create(rte.getMessage(), apiResult.getMessage(), apiResult.getResultCode()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ResponseObject<ResponseError>> handleIllegalArgumentException(IllegalArgumentException e) {
        ResponseError responseError = new ResponseError();
        responseError.setStatus(HttpStatus.BAD_REQUEST.toString());
        responseError.setTitle(HttpStatus.BAD_REQUEST.getReasonPhrase());
        responseError.setDetail(e.getMessage());

        ResponseObject<ResponseError> responseObject = new ResponseObject<>();
        responseObject.addError(responseError);

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .contentType(MediaType.APPLICATION_JSON)
            .body(responseObject);
    }

    /**
     * 장바구니 Biz 관련 Exception 분리
     */
    @ExceptionHandler(CartValidationException.class)
    public ResponseEntity<EscrowCartErrorResponse<String>> handleCartValidationException(CartValidationException e, HttpServletResponse response) {
        e.getEscrowApiResult().setErrorType("CartValidationException");
        return this.cartLogicalErrorResponse(e.getEscrowApiResult(), e, HttpStatus.UNPROCESSABLE_ENTITY, response);
    }

    /**
     * 장바구니 Exception Response
     */
    private ResponseEntity<EscrowCartErrorResponse<String>> cartLogicalErrorResponse(EscrowApiResult result, Exception e, HttpStatus status, HttpServletResponse response) {
        // exception stackTrace 추가
        log.info("result : {}, ", result, e);
        this.setErrorHeader(response, result.getResultCode(), result.getMessage(result.getArgs()));

        // 앱연동 위해 UserAgentType. OsType 추가
        result.setUserAgent(WmpHeaders.getUserAgentType().toString());
        result.setOsType(WmpUserDeviceParserUtils.parse(WmpHeaders.getUserAgent()).getUserDeviceOsType().toString());
        result.setWmpAppName(OrderUtils.getWmpAppName());

        String message = result.getMessage(result.getArgs());
        EscrowCartErrorResponse<String> errorResponse = new EscrowCartErrorResponse<>(result, message, result.getArgs());

        return ResponseEntity
            .status(status)
            .contentType(MediaType.APPLICATION_JSON)
            .body(errorResponse);
    }

    /**
     * 챗봇 Biz 관련 Exception 분리
     */
    @ExceptionHandler(ChatBotValidationException.class)
    public ResponseEntity<ResponseObject<ResponseError>> handleChatBotValidationException(ChatBotValidationException e) {
        e.getEscrowApiResult().setErrorType("ChatBotValidationException");

        EscrowApiResult result = e.getEscrowApiResult();
        log.info("result : {}, ", result, e);

        ResponseError responseError = new ResponseError();
        responseError.setStatus(HttpStatus.UNPROCESSABLE_ENTITY.toString());
        responseError.setTitle(result.getMessage());
        responseError.setDetail(e.getMessage());

        ResponseObject<ResponseError> responseObject = new ResponseObject<>();
        responseObject.addError(responseError);

        return ResponseEntity
            .status(HttpStatus.UNPROCESSABLE_ENTITY)
            .contentType(MediaType.APPLICATION_JSON)
            .body(responseObject);
    }

    /**
     * 공통 validation Exception
     */
    @ExceptionHandler(CommonValidationException.class)
    public ResponseEntity<ResponseObject<ResponseError>> handleCommonValidationException(CommonValidationException e) {
        e.getEscrowApiResult().setErrorType("CommonValidationException");

        // Exception 관련 로그
        EscrowApiResult result = e.getEscrowApiResult();
        log.info(HANDLER_LOG, "CommonValidationException ... escrowApiResult={}", result);

        ResponseError responseError = new ResponseError();
        responseError.setStatus(HttpStatus.UNPROCESSABLE_ENTITY.toString());
        responseError.setTitle(e.getMessage());
        responseError.setDetail(e.getMessage());

        ResponseObject<ResponseError> responseObject = new ResponseObject<>();
        responseObject.addError(responseError);

        return ResponseEntity
            .status(HttpStatus.UNPROCESSABLE_ENTITY)
            .contentType(MediaType.APPLICATION_JSON)
            .body(responseObject);
    }

    /**
     * 컨트롤러내에서 명시적인 오류날 경우 에러정보 json 으로 리턴하는 예외헨들러
     */
    @ExceptionHandler(EscrowApiRuntimeException.class)
    public ResponseEntity<String> handleEscrowApiRuntimeException(EscrowApiRuntimeException e) {
        return new ResponseEntity<>(e.getMessage(), HttpStatus.CONFLICT);
    }

    private String getMessage(Exception e) {
        return ObjectUtils.isEmpty(e) ? "unknown error occurred" : e.toString();
    }

    private void setErrorHeader(HttpServletResponse response, Object errorMessageCode, String errorMessage) {
        response.setHeader("errorMessageCode", String.valueOf(errorMessageCode));
        response.setHeader("errorMessage", WmpUriUtils.encode(errorMessage));
    }
}
