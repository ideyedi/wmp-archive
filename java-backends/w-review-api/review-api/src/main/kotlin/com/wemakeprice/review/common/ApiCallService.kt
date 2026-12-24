package com.wemakeprice.review.common

import com.wemakeprice.review.api.constants.ResourceRouteName
import com.wemakeprice.review.common.exception.ApiCallException
import org.apache.commons.lang3.exception.ExceptionUtils
import org.apache.http.conn.ConnectTimeoutException
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.util.MultiValueMap
import org.springframework.web.client.*
import org.springframework.web.reactive.function.BodyInserters
import org.springframework.web.reactive.function.client.WebClient
import java.net.SocketTimeoutException

@Service
class ApiCallService(
        private val restTemplate: RestTemplate,
        private val webClient: WebClient,
        @Value("\${green.resource-routes.escrow.url}") private val escrow: String,
        @Value("\${green.resource-routes.prod.url}") private val prod: String,
        @Value("\${green.resource-routes.user.url}") private val user: String,
        @Value("\${green.resource-routes.front.url}") private val front: String,
        @Value("\${green.resource-routes.upload-aws.url}") private val uploadAws: String,
        @Value("\${green.resource-routes.point.url}") private val point: String,
        @Value("\${green.resource-routes.ship.url}") private val ship: String,
        @Value("\${green.resource-routes.deal.url}") private val deal: String,
        @Value("\${green.resource-routes.front-partner.url}") private val frontPartner: String,
        @Value("\${green.resource-routes.wondertalk.url}") private val wondertalk: String
) {
    companion object {
        private val log = LoggerFactory.getLogger(ApiCallService::class.java)
    }

    private fun getDomain(routeName: String) = when (routeName) {
        ResourceRouteName.ESCROW        -> escrow
        ResourceRouteName.PROD          -> prod
        ResourceRouteName.USER          -> user
        ResourceRouteName.FRONT         -> front
        ResourceRouteName.UPLOAD_AWS    -> uploadAws
        ResourceRouteName.POINT         -> point
        ResourceRouteName.SHIP          -> ship
        ResourceRouteName.DEAL          -> deal
        ResourceRouteName.FRONT_PARTNER -> frontPartner
        ResourceRouteName.WONDERTALK    -> wondertalk
        else                            -> ""
    }

    @JvmOverloads
    fun <T> getForResponseObject(routeName: String,
                                 resource: String,
                                 typeReference: ParameterizedTypeReference<T>,
                                 headers: HttpHeaders = HttpHeaders()
    ) = exchange("""${getDomain(routeName)}${resource}""",
                 HttpMethod.GET,
                 HttpEntity<Any>(headers),
                 typeReference).body

    @JvmOverloads
    fun <T> getForResponseEntity(routeName: String,
                                 resource: String,
                                 typeReference: ParameterizedTypeReference<T>,
                                 headers: HttpHeaders = HttpHeaders()
    ) = exchange("""${getDomain(routeName)}${resource}""",
                 HttpMethod.GET,
                 HttpEntity<Any>(headers),
                 typeReference)

    @JvmOverloads
    fun <T> postForResponseObject(routeName: String,
                                  obj: Any?,
                                  resource: String,
                                  typeReference: ParameterizedTypeReference<T>,
                                  headers: HttpHeaders = HttpHeaders()
    ) = exchange("""${getDomain(routeName)}${resource}""",
                 HttpMethod.POST,
                 HttpEntity(obj, headers),
                 typeReference).body


    fun <T : Any> postForResponseObjectAsync(routeName: String,
                                             requestBody: Any,
                                             resource: String,
                                             responseBody: T
    ) = webClient.post().uri("""${getDomain(routeName)}${resource}""")
            .contentType(MediaType.APPLICATION_JSON_UTF8).accept(MediaType.APPLICATION_JSON)
            .body(BodyInserters.fromObject(requestBody))
            .retrieve().bodyToMono(responseBody::class.java)

    @JvmOverloads
    fun <T> postForFileUploadResponseObject(routeName: String,
                                            multiValueMap: MultiValueMap<String, Any>,
                                            resource: String,
                                            typeReference: ParameterizedTypeReference<T>,
                                            headers: HttpHeaders = HttpHeaders()
    ) = restTemplate.exchange("""${getDomain(routeName)}${resource}""",
                              HttpMethod.POST,
                              HttpEntity(multiValueMap, headers.apply {
                                  contentType = MediaType.MULTIPART_FORM_DATA
                              }),
                              typeReference).body

    private fun <T> exchange(uri: String,
                             method: HttpMethod,
                             requestEntity: HttpEntity<Any>,
                             responseType: ParameterizedTypeReference<T>
    ) = try {
        restTemplate.exchange(uri, method, requestEntity, responseType)
    } catch (ex: HttpClientErrorException) {
        // httpsStatus가 4xx, 5xx series일 경우
        throw ApiCallException(uri, ex);
    } catch (ex: HttpServerErrorException) {
        // httpsStatus가 4xx, 5xx series일 경우
        throw ApiCallException(uri, ex);
    } catch (ex: UnknownHttpStatusCodeException) {
        // 스프링에서 정의되지 않은 httpStatus 일 경우
        throw ApiCallException(uri, ex);
    } catch (ex: ResourceAccessException) {
        // Request 관련 timeout 예외가 발생한 경우.
        if (ex.cause is SocketTimeoutException || ex.cause is ConnectTimeoutException) {
            // timeout Exception
            throw ApiCallException(ex);
        }
        throw ApiCallException(uri, ex);
    } catch (ex: Exception) {
        // 그 외 기타 Exception 일 경우
        throw ApiCallException(uri, ex);
    }
}