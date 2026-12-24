package com.wemakeprice.review.core

import com.wemakeprice.green.web.client.model.ResponseError
import com.wemakeprice.review.api.error.ErrorStatus
import com.wemakeprice.review.api.exception.*
import com.wemakeprice.review.core.exception.*
import org.apache.commons.lang3.exception.ExceptionUtils
import org.slf4j.LoggerFactory
import org.springframework.core.MethodParameter
import org.springframework.http.*
import org.springframework.http.converter.HttpMessageConverter
import org.springframework.util.StringUtils
import org.springframework.web.bind.ServletRequestBindingException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.multipart.MaxUploadSizeExceededException
import org.springframework.web.multipart.support.MissingServletRequestPartException
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdvice
import java.lang.reflect.Type
import java.net.InetAddress
import java.net.UnknownHostException
import java.util.*
import javax.annotation.PostConstruct
import javax.servlet.http.HttpServletRequest

@ControllerAdvice
class ExceptionAdvice : RequestBodyAdvice {
    companion object {
        private val log = LoggerFactory.getLogger(ExceptionAdvice::class.java)
    }

    private var requestBody: Any? = null

    private lateinit var exceptionFormat2RequestInfo: String

    @PostConstruct
    private fun init() {
        val ip: InetAddress

        try {
            ip = InetAddress.getLocalHost()
            val hostAddress = ip.hostAddress
            exceptionFormat2RequestInfo = "[$hostAddress] API EXCEPTION OCCURRED! httpStatus:{}, requestInfo: {}, {}"
        } catch (e: UnknownHostException) {
            log.error("An error occurred while getting a hostname from server. Caused by - ", e)
        }
    }

    override fun beforeBodyRead(inputMessage: HttpInputMessage,
                                parameter: MethodParameter,
                                targetType: Type,
                                converterType: Class<out HttpMessageConverter<*>>
    ): HttpInputMessage {
        return inputMessage
    }

    override fun handleEmptyBody(body: Any?,
                                 inputMessage: HttpInputMessage,
                                 parameter: MethodParameter,
                                 targetType: Type,
                                 converterType: Class<out HttpMessageConverter<*>>
    ): Any? {
        return body
    }

    override fun supports(methodParameter: MethodParameter,
                          targetType: Type,
                          converterType: Class<out HttpMessageConverter<*>>
    ): Boolean {
        return true
    }

    override fun afterBodyRead(body: Any,
                               inputMessage: HttpInputMessage,
                               parameter: MethodParameter,
                               targetType: Type,
                               converterType: Class<out HttpMessageConverter<*>>
    ): Any {
        this.requestBody = body
        return body
    }

    private fun getJsonHeader(): HttpHeaders {
        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON_UTF8
        return headers
    }

    /**
     * 리뷰2.0 예외처리
     */
    @ExceptionHandler(ReviewExceptionAbstract::class)
    fun handleException(req: HttpServletRequest, ex: ReviewExceptionAbstract) =
            log.error(exceptionFormat2RequestInfo,
                      ex.httpStatus.value(),
                      getRequestInfo(req),
                      ExceptionUtils.getStackTrace(ex)).let {
                getResponseEntity(ex)
            }

    /**
     * 리뷰2.0 로그인 예외처리
     */
    @ExceptionHandler(ServletRequestBindingException::class)
    fun handleException(req: HttpServletRequest, ex: ServletRequestBindingException) =
            if (ex.localizedMessage.contains("wmp-mid")) {
                getResponseEntity(ReviewRequireLoginException())
            } else {
                getResponseEntity(ReviewHaveNotRequireParameterException())
            }

    /**
     * 리뷰2.0 파일 업로드 예외처리
     */
    @ExceptionHandler(MaxUploadSizeExceededException::class)
    fun handleException(req: HttpServletRequest, ex: MaxUploadSizeExceededException) =
            getResponseEntity(ReviewRequestTooLargeException())

    /**
     * 리뷰2.0 타입 미스매치 예외처리
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleException(req: HttpServletRequest, ex: MethodArgumentTypeMismatchException) =
            getResponseEntity(ReviewTypeMismatchException())

    /**
     * 리뷰2.0 unknown 예외처리
     */
    @ExceptionHandler(Throwable::class)
    fun handleException(req: HttpServletRequest, ex: Throwable) =
            ResponseCode.UNKNOWN_EXCEPTION.let {
                log.error("API THROWABLE EXCEPTION OCCURRED! httpStatus:{}, requestInfo: {}, {}",
                          it.httpStatus.value(), getRequestInfo(req), ExceptionUtils.getStackTrace(ex))

                ResponseEntity(
                        ResponseError(
                                code = it.code,
                                detail = ex.toString()
                        ).getErrors(),
                        getJsonHeader(),
                        it.httpStatus
                )
            }

    private fun getResponseEntity(ex: ReviewExceptionAbstract) =
            ResponseEntity(
                    ResponseError(
                            code = ex.code,
                            detail = ex.message
                    ).getErrors(),
                    getJsonHeader(),
                    ex.httpStatus
            )

    /**
     * 이하 배송2.0 리뷰 예외처리
     */

    @ExceptionHandler(LoginUserInfoNotExistException::class)
    fun loginUserInfoNotExistExceptionHandler(request: HttpServletRequest?, ex: Exception): ResponseEntity<Any?>? {
        log.error(exceptionFormat2RequestInfo, HttpStatus.NOT_FOUND.value(), getRequestInfo(request), ex.toString())

        val error = ErrorStatus()
        error.code = 100305
        error.description = "로그인 유저가 존재하지 않습니다."
        return errorWrap(ResponseEntity(error, HttpStatus.NOT_FOUND))
    }

    @ExceptionHandler(ReviewInfoNotExistException::class)
    fun reviewInfoNotExistExceptionHandler(request: HttpServletRequest?, ex: Exception): ResponseEntity<Any?>? {
        log.error(exceptionFormat2RequestInfo, HttpStatus.FORBIDDEN.value(), getRequestInfo(request), ex.toString())

        val error = ErrorStatus()
        error.code = 100300
        error.description = "구매후기 정보가 존재하지 않습니다."
        return errorWrap(ResponseEntity(error, HttpStatus.FORBIDDEN))
    }

    @ExceptionHandler(WriterAuthException::class)
    fun writerAuthExceptionHandler(request: HttpServletRequest?, ex: Exception): ResponseEntity<Any?>? {
        log.error(exceptionFormat2RequestInfo, HttpStatus.CONFLICT.value(), getRequestInfo(request), ex.toString())

        val error = ErrorStatus()
        error.code = 100100
        error.description = "본인이 작성한 구매후기만 삭제가 가능합니다."
        return errorWrap(ResponseEntity(error, HttpStatus.CONFLICT))
    }

    @ExceptionHandler(SpecNotAllowException::class)
    fun specNotAllowExceptionHandler(request: HttpServletRequest?, ex: SpecNotAllowException): ResponseEntity<Any?>? {
        log.error(exceptionFormat2RequestInfo, HttpStatus.BAD_REQUEST.value(), getRequestInfo(request), ex.toString())

        val error = ErrorStatus()
        error.code = 100401
        error.description = ex.message
        return errorWrap(ResponseEntity(error, HttpStatus.BAD_REQUEST))
    }

    @ExceptionHandler(ProdInfoNotExistException::class)
    fun prodInfoNotExistExceptionHandler(request: HttpServletRequest?, ex: Exception): ResponseEntity<Any?>? {
        log.error(exceptionFormat2RequestInfo, HttpStatus.NOT_FOUND.value(), getRequestInfo(request), ex.toString())

        val error = ErrorStatus()
        error.code = 100302
        error.description = "상품정보가 존재하지 않습니다."
        return errorWrap(ResponseEntity(error, HttpStatus.NOT_FOUND))
    }

    @ExceptionHandler(ModifySelfException::class)
    fun modifySelfExceptionHandler(request: HttpServletRequest?, ex: Exception): ResponseEntity<Any?>? {
        log.error(exceptionFormat2RequestInfo, HttpStatus.CONFLICT.value(), getRequestInfo(request), ex.toString())

        val error = ErrorStatus()
        error.code = 100105
        error.description = "본인이 작성한 구매 후기만 수정이 가능합니다."
        return errorWrap(ResponseEntity(error, HttpStatus.CONFLICT))
    }

    @ExceptionHandler(BuyCountException::class)
    fun buyCountExceptionHandler(request: HttpServletRequest?, ex: Exception): ResponseEntity<Any?>? {
        log.error(exceptionFormat2RequestInfo, HttpStatus.CONFLICT.value(), getRequestInfo(request), ex.toString())

        val error = ErrorStatus()
        error.code = 100102
        error.description = "구매후기는 주문건당 1회만 가능합니다."
        return errorWrap(ResponseEntity(error, HttpStatus.CONFLICT))
    }

    @ExceptionHandler(ReviewInfoDelOrBlindException::class)
    fun reviewInfoDelOrBlindException(request: HttpServletRequest?, ex: Exception): ResponseEntity<Any?>? {
        log.error(exceptionFormat2RequestInfo,
                  HttpStatus.NOT_ACCEPTABLE.value(),
                  getRequestInfo(request),
                  ex.toString())

        val error = ErrorStatus()
        error.code = 100306
        error.description = "삭제 되었거나 블라인드 처리된 구매후기 입니다."
        return errorWrap(ResponseEntity(error, HttpStatus.NOT_ACCEPTABLE))
    }

    @ExceptionHandler(OrderInfoNotMatchException::class)
    fun selfReviewExceptionHandler(request: HttpServletRequest?, ex: Exception): ResponseEntity<Any?>? {
        log.error(exceptionFormat2RequestInfo, HttpStatus.CONFLICT.value(), getRequestInfo(request), ex.toString())

        val error = ErrorStatus()
        error.code = 100103
        error.description = "본인이 주문한 건에 대해서만 구매후기를 작성하실 수 있습니다."
        return errorWrap(ResponseEntity(error, HttpStatus.CONFLICT))
    }

    @ExceptionHandler(MissingServletRequestPartException::class)
    fun handleMissingServletRequestPartException(request: HttpServletRequest?, ex: Exception): ResponseEntity<*>? {
        log.error(exceptionFormat2RequestInfo, HttpStatus.CONFLICT.value(), getRequestInfo(request), ex.toString())
        return getResponseEntity(ReviewHaveNotRequireParameterException())
    }

    private fun errorWrap(responseEntity: ResponseEntity<ErrorStatus>): ResponseEntity<Any?>? {
        val errorStatus = responseEntity.body
        val responseError = ResponseError()
        responseError.status = responseEntity.statusCode.toString()
        responseError.detail = errorStatus!!.description
        responseError.code = errorStatus.code.toString()

        val map: MutableMap<String, List<ResponseError>> = HashMap()
        map["errors"] = listOf(responseError)

        return ResponseEntity(map, responseEntity.statusCode)
    }

    private fun getRequestInfo(request: HttpServletRequest?): String =
            if (request == null) {
                ""
            } else {
                "<url:${request.requestURL.toString() + (if (StringUtils.isEmpty(request.queryString)) "" else "?" + request.queryString)}>" +
                ", <requestMethod:" + request.method + ">" +
                ", <wmp-mid:" + request.getHeader("wmp-mid") + ">"
            }
}