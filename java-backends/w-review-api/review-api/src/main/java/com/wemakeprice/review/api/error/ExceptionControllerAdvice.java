package com.wemakeprice.review.api.error;

import com.wemakeprice.green.web.client.model.ResponseError;
import com.wemakeprice.green.web.client.model.ResponseErrorSource;
import com.wemakeprice.green.web.client.model.ResponseObject;
import com.wemakeprice.review.api.exception.*;
import com.wemakeprice.review.common.exception.ApiCallException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.http.*;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
//@ControllerAdvice
public class ExceptionControllerAdvice {

    private static final String META_INFO = "review-api";
    private static String exceptionFormat2RequestInfo;
    private static String exceptionFormat3RequestInfo;

    @PostConstruct
    private static void init() {
        InetAddress ip;

        try {
            ip = InetAddress.getLocalHost();
            String hostAddress = ip.getHostAddress();
            exceptionFormat2RequestInfo = "[" + hostAddress + "] API EXCEPTION OCCURRED! httpStatus:{}, requestInfo: {}, {}";
            exceptionFormat3RequestInfo = "[" + hostAddress + "] API EXCEPTION OCCURRED! httpStatus:{}, requestInfo: {}, {}, {}";
        } catch (UnknownHostException e) {
            log.error("An error occurred while getting a hostname from server. Caused by - ", e);
        }
    }

    @ExceptionHandler(PointApiFailException.class)
    public ResponseEntity<Object> pointApiFailExceptionHandler(HttpServletRequest request, PointApiFailException ex) {
        log.error(exceptionFormat3RequestInfo, HttpStatus.FAILED_DEPENDENCY.value(), this.getRequestInfo(request), ex.toString(), ex.getMessage());

        ErrorStatus error = new ErrorStatus();
        error.setCode(100500);
        error.setDescription("구매후기 등록에 실패하였습니다. 잠시 후 다시 시도해주세요.");

        return errorWrap(new ResponseEntity<>(error, HttpStatus.FAILED_DEPENDENCY));
    }

    @ExceptionHandler(SpecNotAllowException.class)
    public ResponseEntity<Object> specNotAllowExceptionHandler(HttpServletRequest request, SpecNotAllowException ex) {
        log.error(exceptionFormat2RequestInfo, HttpStatus.BAD_REQUEST.value(), this.getRequestInfo(request), ex.getErrorMessage());
        ErrorStatus error = new ErrorStatus();
        error.setCode(100401);
        error.setDescription(ex.getMessage());
        return errorWrap(new ResponseEntity<>(error, HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Object> methodArgumentTypeMismatchExceptionHandler(
            HttpServletRequest request, MethodArgumentTypeMismatchException ex) {
        log.error(exceptionFormat3RequestInfo, HttpStatus.BAD_REQUEST.value(), this.getRequestInfo(request),
                ex.toString(), ex.getMessage());
        ErrorStatus error = new ErrorStatus();
        error.setCode(100401);
        error.setDescription(ex.getMessage());
        return errorWrap(new ResponseEntity<>(error, HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler(ReviewInfoDelOrBlindException.class)
    public ResponseEntity<Object> reviewInfoDelOrBlindException(HttpServletRequest request, Exception ex) {
        log.error(exceptionFormat2RequestInfo, HttpStatus.NOT_ACCEPTABLE.value(), this.getRequestInfo(request), ex.toString());
        ErrorStatus error = new ErrorStatus();
        error.setCode(100306);
        error.setDescription("삭제 되었거나 블라인드 처리된 구매후기 입니다.");
        return errorWrap(new ResponseEntity<>(error, HttpStatus.NOT_ACCEPTABLE));
    }

    @ExceptionHandler(LoginUserInfoNotExistException.class)
    public ResponseEntity<Object> loginUserInfoNotExistExceptionHandler(HttpServletRequest request, Exception ex) {
        log.error(exceptionFormat2RequestInfo, HttpStatus.NOT_FOUND.value(), this.getRequestInfo(request), ex.toString());
        ErrorStatus error = new ErrorStatus();
        error.setCode(100305);
        error.setDescription("로그인 유저가 존재하지 않습니다.");
        return errorWrap(new ResponseEntity<>(error, HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(AttachInfoNotExistException.class)
    public ResponseEntity<Object> attachInfoNotExistExceptionHandler(HttpServletRequest request, Exception ex) {
        log.error(exceptionFormat2RequestInfo, HttpStatus.NOT_FOUND.value(), this.getRequestInfo(request), ex.toString());
        ErrorStatus error = new ErrorStatus();
        error.setCode(100304);
        error.setDescription("첨부파일 정보가 존재하지 않습니다.");
        return errorWrap(new ResponseEntity<>(error, HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(OrderInfoNotExistException.class)
    public ResponseEntity<Object> orderInfoNotExistExceptionHandler(HttpServletRequest request, Exception ex) {
        log.error(exceptionFormat2RequestInfo, HttpStatus.NOT_FOUND.value(), this.getRequestInfo(request), ex.toString());
        ErrorStatus error = new ErrorStatus();
        error.setCode(100303);
        error.setDescription("주문정보가 존재하지 않습니다.");
        return errorWrap(new ResponseEntity<>(error, HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(ProdInfoNotExistException.class)
    public ResponseEntity<Object> prodInfoNotExistExceptionHandler(HttpServletRequest request, Exception ex) {
        log.error(exceptionFormat2RequestInfo, HttpStatus.NOT_FOUND.value(), this.getRequestInfo(request), ex.toString());
        ErrorStatus error = new ErrorStatus();
        error.setCode(100302);
        error.setDescription("상품정보가 존재하지 않습니다.");
        return errorWrap(new ResponseEntity<>(error, HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(ReportInfoNotExistException.class)
    public ResponseEntity<Object> reportInfoNotExistExceptionHandler(HttpServletRequest request, Exception ex) {
        log.error(exceptionFormat2RequestInfo, HttpStatus.NOT_FOUND.value(), this.getRequestInfo(request), ex.toString());
        ErrorStatus error = new ErrorStatus();
        error.setCode(100301);
        error.setDescription("신고하기 정보가 존재하지 않습니다.");
        return errorWrap(new ResponseEntity<>(error, HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(ReviewInfoNotExistException.class)
    public ResponseEntity<Object> reviewInfoNotExistExceptionHandler(HttpServletRequest request, Exception ex) {
        log.error(exceptionFormat2RequestInfo, HttpStatus.FORBIDDEN.value(), this.getRequestInfo(request), ex.toString());
        ErrorStatus error = new ErrorStatus();
        error.setCode(100300);
        error.setDescription("구매후기 정보가 존재하지 않습니다.");
        return errorWrap(new ResponseEntity<>(error, HttpStatus.FORBIDDEN));
    }

    @ExceptionHandler(DuplicateContentException.class)
    public ResponseEntity<Object> duplicateContentHandler(HttpServletRequest request, Exception ex) {
        log.error(exceptionFormat2RequestInfo, HttpStatus.FORBIDDEN.value(), this.getRequestInfo(request), ex.toString());
        ErrorStatus error = new ErrorStatus();
        error.setCode(100200);
        error.setDescription("반복된 단어로 등록이 불가합니다.");
        return errorWrap(new ResponseEntity<>(error, HttpStatus.FORBIDDEN));
    }

    @ExceptionHandler(ModifySelfException.class)
    public ResponseEntity<Object> modifySelfExceptionHandler(HttpServletRequest request, Exception ex) {
        log.error(exceptionFormat2RequestInfo, HttpStatus.CONFLICT.value(), this.getRequestInfo(request), ex.toString());
        ErrorStatus error = new ErrorStatus();
        error.setCode(100105);
        error.setDescription("본인이 작성한 구매 후기만 수정이 가능합니다.");
        return errorWrap(new ResponseEntity<>(error, HttpStatus.CONFLICT));
    }

    @ExceptionHandler(OrderInfoNotMatchException.class)
    public ResponseEntity<Object> selfReviewExceptionHandler(HttpServletRequest request, Exception ex) {
        log.error(exceptionFormat2RequestInfo, HttpStatus.CONFLICT.value(), this.getRequestInfo(request), ex.toString());
        ErrorStatus error = new ErrorStatus();
        error.setCode(100103);
        error.setDescription("본인이 주문한 건에 대해서만 구매후기를 작성하실 수 있습니다.");
        return errorWrap(new ResponseEntity<>(error, HttpStatus.CONFLICT));
    }

    @ExceptionHandler(BuyCountException.class)
    public ResponseEntity<Object> buyCountExceptionHandler(HttpServletRequest request, Exception ex) {
        log.error(exceptionFormat2RequestInfo, HttpStatus.CONFLICT.value(), this.getRequestInfo(request), ex.toString());
        ErrorStatus error = new ErrorStatus();
        error.setCode(100102);
        error.setDescription("구매후기는 주문건당 1회만 가능합니다.");
        return errorWrap(new ResponseEntity<>(error, HttpStatus.CONFLICT));
    }

    @ExceptionHandler(WriterAuthException.class)
    public ResponseEntity<Object> writerAuthExceptionHandler(HttpServletRequest request, Exception ex) {
        log.error(exceptionFormat2RequestInfo, HttpStatus.CONFLICT.value(), this.getRequestInfo(request), ex.toString());
        ErrorStatus error = new ErrorStatus();
        error.setCode(100100);
        error.setDescription("본인이 작성한 구매후기만 삭제가 가능합니다.");
        return errorWrap(new ResponseEntity<>(error, HttpStatus.CONFLICT));
    }

    @ExceptionHandler(SellerException.class)
    public ResponseEntity<Object> sellerExceptionHandler(HttpServletRequest request, Exception ex) {
        log.error(exceptionFormat2RequestInfo, HttpStatus.CONFLICT.value(), this.getRequestInfo(request), ex.toString());
        ErrorStatus error = new ErrorStatus();
        error.setCode(100101);
        error.setDescription("판매자는 구매후기를 작성하실 수 없습니다.");
        return errorWrap(new ResponseEntity<>(error, HttpStatus.CONFLICT));
    }

    @ExceptionHandler(Throwable.class)
    public ResponseEntity<Object> exceptionHandler(HttpServletRequest request, Throwable ex) {
        log.error("API THROWABLE EXCEPTION OCCURRED! httpStatus:{}, requestInfo: {}, {}", HttpStatus.INTERNAL_SERVER_ERROR.value(), this.getRequestInfo(request), ExceptionUtils.getStackTrace(ex));
        ErrorStatus error = new ErrorStatus();
        error.setCode(99999);
        error.setDescription(StringUtils.isEmpty(ex.getMessage()) ? ExceptionUtils.getRootCauseMessage(ex) : ex.getMessage());
        return errorWrap(new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR));
    }

    /**
     * Resttemplate 사용 시 resource api 호출 이거나, gateway 를 통한 호출 시 발생하는 예외를 처리하는 핸들러<p> <p/> 전달되는
     * Exception의 type에 따라 리턴되는 값이 변경된다. 세부내용은 하단의 내용을 참조한다. <p/>
     * <pre>
     * 1. RestClientResponseException 이 발생 할 경우
     *  - 리턴 : status, ResponseBody 그대로 전달
     *
     * 2. 기타 그외의 exception
     *  - 리턴 : status만 변경(500), ResponseObject를 전달
     *   * unknownHostException, IOException 등의 기타 Exception 처리
     *   * 에러 내용을 ResponseObject로 담아 전달
     * </pre>
     *
     * @param req HttpServletRequest
     * @param ex  ResourceClientException
     * @return responseEntity
     * @see RestClientResponseException
     * @see ApiCallException
     * @see com.wemakeprice.review.common.exception.ApiCallException;
     * @see ResponseObject
     * @see ResponseError
     */
    @ExceptionHandler(ApiCallException.class)
    public HttpEntity<Object> handleResourceClientException(HttpServletRequest req, HttpServletResponse res,
                                                            ApiCallException ex) {

        Throwable cause = ex.getCause();
        /*
         * 1. RestClientResponseException이 발생 할 경우
         * 리턴 : status, ResponseBody 그대로 전달
         */
        if (cause instanceof RestClientResponseException) {
            res.setStatus(ex.getHttpStatus());

            //TODO 에러로그에 getResponseBodyAsString() html 모두 노출되는것 확인이 필요함
            log.error("ResourceClientException Error!!! partnerUri:{}, resourceUrl:{}, httpStatus:{}, getResponseBody:{}", req.getRequestURI(),
                    ex.getResourceUrl(), ex.getHttpStatus(), ((RestClientResponseException) cause).getResponseBodyAsString());
            /*
             * 2. 기타 그외의 exception
             * 리턴 : status 지정(500), 에러 내용은 ResponseObject로 담아 전달
             */
        } else {
            res.setStatus(500);
            ResponseObject responseObject = setResponseObjectForException(req, ex, HttpStatus.INTERNAL_SERVER_ERROR, false);

            log.error("ResourceClientException Error!!! partnerUri:{}, resourceUrl:{}, httpStatus:{}, getResponseObject:{}, trace:{}", req.getRequestURI(),
                    ex.getResourceUrl(), ex.getHttpStatus(), responseObject, ExceptionUtils.getStackTrace(ex));

            HttpHeaders httpHeaders = createHttpHeaders();
            return new HttpEntity<>(responseObject, httpHeaders);
        }

        HttpHeaders httpHeaders = createHttpHeaders();
        //TODO [AP-118]responseHeaders를 Entity에 같이 전달할 경우 ajax로 응답받을 시 지연이 발생되며 Response body를 받아오지 못함(Transfer-Encoding:chunked 이슈)
        //추후 해당부분 세부분석 필요
        return new HttpEntity<>(ex.getResponseBody(), httpHeaders);
    }

    /**
     * 404 error not found 예외처리<p>
     *
     * @param req HttpServletRequest
     * @return 'httpStatus'와 json타입으로 return
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Object noHandlerFoundException(HttpServletRequest req,
                                          Exception ex) {
        log.warn("404 Not Found Error!!! <partnerUri:{}>, <RequestMethod:{}>, <HttpStatus:{}>", req.getRequestURI(), req.getMethod(),
                HttpStatus.NOT_FOUND.value());
        ResponseObject responseObject = setResponseObjectForException(req, ex, HttpStatus.NOT_FOUND, true);

        HttpHeaders httpHeaders = createHttpHeaders();
        return new ResponseEntity<>(responseObject, httpHeaders, HttpStatus.NOT_FOUND);
    }

    /**
     * 에러 로그에 추가될 request 정보를 추출하여 반환.
     */
    private String getRequestInfo(HttpServletRequest request) {
        String result = "";
        if (request != null) {
            result = "<url:" + request.getRequestURL().toString() + (StringUtils.isEmpty(request.getQueryString()) ? "" : "?" + request.getQueryString()) + ">";
            result += ", <requestMethod:" + request.getMethod() + ">";
            result += ", <wmp-mid:" + request.getHeader("wmp-mid") + ">";
        }
        return result;
    }

    private ResponseEntity<Object> errorWrap(ResponseEntity<ErrorStatus> responseEntity) {
        ErrorStatus errorStatus = responseEntity.getBody();
        ResponseError responseError = new ResponseError();
        responseError.setStatus(responseEntity.getStatusCode().toString());
        responseError.setDetail(errorStatus.getDescription());
        responseError.setCode(errorStatus.getCode().toString());

        Map<String, List<ResponseError>> map = new HashMap<>();
        map.put("errors", Arrays.asList(responseError));

        return new ResponseEntity<>(map, responseEntity.getStatusCode());
    }

    /**
     * 에러 발생 시 리턴 할 ResponseObject를 spec에 맞춰 생성해주는 메소드<br> useMeta의 경우 게이트웨이 내부에서 발생한 에러구분 플래그로
     * true일 경우 meta정보를 입력한다. <p/> {@code}
     * <pre>
     * ex) ResponseObject responseObject =
     *         setResponseObjectForException(req, ex, httpStatus, false);
     * </pre>
     * <p/> 이는 신규파트너 내부 발생 에러인지, api에서 발생한 에러인지 구분을 위한 용도로 useMeta를 true로 하게 되면,<br> ResponseObject의
     * 하위 요소인 {@link ResponseError#meta} 내에 메타 정보를 입력하여 구분할 수 있도록 하게 한다.
     *
     * @param request    HttpServletRequest
     * @param ex         Exception
     * @param httpStatus ResponseObject 내에 입력할 HttpStatus
     * @param useMeta    게이트웨이 내부에서 발생한 에러구분 플래그. true일 경우 meta정보를 입력한다
     * @return ResponseObject
     */
    private ResponseObject setResponseObjectForException(HttpServletRequest request, Exception ex, HttpStatus httpStatus, boolean useMeta) {
        //ResponseError 설정
        ResponseError responseError = new ResponseError();
        responseError.setStatus(httpStatus.toString());

        ResponseErrorSource responseErrorSource = new ResponseErrorSource();
        responseErrorSource.setPointer(request.getRequestURI());

        responseError.setSource(responseErrorSource);
        responseError.setTitle(ExceptionUtils.getMessage(ex));
        responseError.setDetail(ExceptionUtils.getStackTrace(ex));

        //게이트웨이 내부에서 발생한 에러 구분을 위해 meta정보를 입력
        if (useMeta) {
            responseError.setMeta(META_INFO);
        }

        //ResponseObject 설정
        ResponseObject responseObject = new ResponseObject();
        responseObject.addError(responseError);

        return responseObject;
    }

    /**
     * 에러 전달시 사용할 HttpHeaders 생성<p> <p/> char : UTF-8<br> MediaType : application/json
     *
     * @return HttpHeaders
     */
    private HttpHeaders createHttpHeaders() {
        HttpHeaders httpHeaders = new HttpHeaders();
        Charset utf8 = Charset.forName("UTF-8");
        MediaType mediaType = new MediaType(MediaType.APPLICATION_JSON_UTF8, utf8);
        httpHeaders.setContentType(mediaType);

        return httpHeaders;
    }

}
