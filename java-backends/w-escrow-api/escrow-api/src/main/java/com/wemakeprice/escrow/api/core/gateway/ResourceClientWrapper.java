package com.wemakeprice.escrow.api.core.gateway;

import com.wemakeprice.green.crypto.CryptoUserService;
import com.wemakeprice.green.util.WmpCookieUtils;
import com.wemakeprice.green.util.WmpUriUtils;
import com.wemakeprice.green.web.client.ResourceClient;
import com.wemakeprice.green.web.client.model.ResponseObject;
import com.wemakeprice.order.adaptor.v1.wmember.MembershipKey;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class ResourceClientWrapper {

    private final ResourceClient resourceClient;
    private final CryptoUserService cryptoUserService;

    /**
     * Object Post방식
     */
    public ResponseObject postForResponseObject(String resourceName, Object postObject, String uri, ParameterizedTypeReference typeReference) {
        ResponseEntity<ResponseObject> responseEntity = postForResponseEntity(resourceName, postObject, uri, typeReference);
        return responseEntity.getBody();
    }

    /**
     * Entiry Post방식
     */
    public ResponseEntity postForResponseEntity(String resourceName, Object postObject, String uri, ParameterizedTypeReference typeReference) {

        HttpHeaders httpHeaders = new HttpHeaders();
        setCommonHeaderAttribute(httpHeaders);

        HttpEntity<?> httpEntity = new HttpEntity<>(postObject,httpHeaders);
        String requestUrl = createRequestUrl(uri, resourceName);

        return exchange(requestUrl, HttpMethod.POST, httpEntity, typeReference);
    }

    public ResponseObject getForResponseObject(String resourceName, String uri, ParameterizedTypeReference typeReference) {
        ResponseEntity<ResponseObject> responseEntity = getForResponseEntity(resourceName, uri, typeReference);
        return responseEntity.getBody();
    }

    public ResponseEntity getForResponseEntity(String resourceName, String uri, ParameterizedTypeReference typeReference) {

        HttpHeaders httpHeaders = new HttpHeaders();
        setCommonHeaderAttribute(httpHeaders);

        HttpEntity<?> httpEntity = new HttpEntity<>(httpHeaders);
        String requestUrl = createRequestUrl(uri, resourceName);

        return exchange(requestUrl, HttpMethod.GET, httpEntity, typeReference);
    }

    public ResponseObject postForResponseObject(String resourceName, Object postObject, String uri, HttpHeaders httpHeaders, ParameterizedTypeReference typeReference) {
        ResponseEntity<ResponseObject> responseEntity = postForResponseEntity(resourceName, postObject, uri, httpHeaders, typeReference);
        return responseEntity.getBody();
    }

    public ResponseEntity postForResponseEntity(String resourceName, Object postObject, String uri, HttpHeaders httpHeaders, ParameterizedTypeReference typeReference) {

        setCommonHeaderAttribute(httpHeaders);

        HttpEntity<?> httpEntity = new HttpEntity<>(postObject, httpHeaders);
        String url = createRequestUrl(uri, resourceName);

        return exchange(url, HttpMethod.POST, httpEntity, typeReference);
    }

    public ResponseObject getForResponseObject(String resourceName, String uri, HttpHeaders httpHeaders, ParameterizedTypeReference typeReference) {
        ResponseEntity<ResponseObject> responseEntity = getForResponseEntity(resourceName, uri, httpHeaders, typeReference);
        return responseEntity.getBody();
    }

    public ResponseEntity getForResponseEntity(String resourceName, String uri, HttpHeaders httpHeaders, ParameterizedTypeReference typeReference) {

        setCommonHeaderAttribute(httpHeaders);

        HttpEntity<?> httpEntity = new HttpEntity<>(httpHeaders);
        String url = createRequestUrl(uri, resourceName);

        return exchange(url, HttpMethod.GET, httpEntity, typeReference);
    }

    public ResponseObject getForResponseObject(ResourceClient otherResourceClient, String resourceName, String uri, ParameterizedTypeReference typeReference) {
        ResponseEntity<ResponseObject> responseEntity = getForResponseEntity(otherResourceClient, resourceName, uri, typeReference);
        return responseEntity.getBody();
    }

    public ResponseEntity getForResponseEntity(ResourceClient otherResourceClient, String resourceName, String uri, ParameterizedTypeReference typeReference) {

        HttpHeaders httpHeaders = new HttpHeaders();
        setCommonHeaderAttribute(httpHeaders);

        HttpEntity<?> httpEntity = new HttpEntity<>(httpHeaders);
        String url = createRequestUrl(uri, resourceName);

        return exchange(otherResourceClient, url, HttpMethod.GET, httpEntity, typeReference);
    }

    /**
     * exchange 호출
     */
    public ResponseEntity exchange(String requestUrl, HttpMethod httpMethod, HttpEntity<?> httpEntity, ParameterizedTypeReference typeReference) {
        return resourceClient.exchange(requestUrl, httpMethod, httpEntity, typeReference);
    }

    public ResponseEntity exchange(ResourceClient otherResourceClient, String url, HttpMethod httpMethod, HttpEntity<?> httpEntity, ParameterizedTypeReference typeReference) {
        return otherResourceClient.exchange(url, httpMethod, httpEntity, typeReference);
    }

    /**
     * 커스텀헤더 생성
     */
    public void setCommonHeaderAttribute(HttpHeaders headers) {
        // VIP 회원인 경우
        String  membershipCookie = WmpCookieUtils.getCookieValue(MembershipKey.COOKIE);
        if (membershipCookie != null){
            headers.set(MembershipKey.REQUEST_HEADER, WmpUriUtils.encode(cryptoUserService.decryptToken(membershipCookie)));
        }
    }

    /**
     * API Full Url 생성
     *
     * @param uri          API url
     * @param resourceName API명
     */
    private String createRequestUrl(String uri, String resourceName) {
        return resourceClient.getResourceUrl(resourceName, uri);
    }
}
