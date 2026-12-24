package com.wemakeprice.escrow.api.service.cart;

import static com.wemakeprice.escrow.api.service.cart.PrdServiceHelper.DBType;

import com.wemakeprice.escrow.api.core.gateway.ResourceClientWrapper;
import com.wemakeprice.escrow.common.dto.common.AdditionalOrderCompleteInfo;
import com.wemakeprice.escrow.common.dto.prod.OptionParam;
import com.wemakeprice.escrow.common.dto.prod.OptionProd;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.response.ApiName;
import com.wemakeprice.escrow.common.dto.response.ApiType;
import com.wemakeprice.green.web.client.model.ResponseObject;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * Created by we on 2017- 3- 15.
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class PrdService {

    private final ResourceClientWrapper resourceClientWrapper;


    /**
     * fdeal-api) 상품조회 - 선택형 일부옵션 통합버전
     * 회원에 대해서만 배송비 즉시할인을 적용한 배송비를 준다.
     */
    public List<Prod> optionSelectV2(List<OptionProd> optionProds, DBType dbType, long mid) {
        if (CollectionUtils.isEmpty(optionProds)) {
            return Collections.emptyList();
        }

        OptionParam optionParam = new OptionParam();
        optionParam.setDataBaseType(dbType.name());
        optionParam.setUserType((mid <= 0) ? "NONMEMBER" : "MEMBER");
        optionParam.setProds(optionProds);

        ResponseObject<List<Prod>> responseObject = resourceClientWrapper.postForResponseObject(
            ApiType.PRODUCT.getId(), optionParam, ApiName.PROD_OPTION_SELECT_NEW.getPath(), new ParameterizedTypeReference<ResponseObject<List<Prod>>>() {
            });

        return responseObject.getData();
    }

    /**
     * fdeal-api) 상품조회 - 선택형 전체옵션 통합버전
     * 회원에 대해서만 배송비 즉시할인을 적용한 배송비를 준다.
     */
    public List<Prod> optionAllV2(List<OptionProd> optionProds, DBType dbType, long mid) {
        OptionParam optionParam = new OptionParam();
        optionParam.setDataBaseType(dbType.name());
        optionParam.setUserType((mid <= 0) ? "NONMEMBER" : "MEMBER");
        optionParam.setProds(optionProds);

        ResponseObject<List<Prod>> responseObject = resourceClientWrapper.postForResponseObject(
            ApiType.PRODUCT.getId(), optionParam, ApiName.PROD_OPTION_ALL_NEW.getPath(), new ParameterizedTypeReference<ResponseObject<List<Prod>>>() {
            });

        return responseObject.getData();
    }

    /**
     * fdeal-api) 상품조회 - 선택형 전체옵션 통합버전
     * 회원에 대해서만 배송비 즉시할인을 적용한 배송비를 준다.
     */
    public List<Prod> optionAllV2(List<OptionProd> optionProds) {
        OptionParam optionParam = new OptionParam();
        optionParam.setProds(optionProds);

        ResponseObject<List<Prod>> responseObject = resourceClientWrapper.postForResponseObject(
            ApiType.PRODUCT.getId(), optionParam, ApiName.PROD_OPTION_ALL_NEW.getPath(), new ParameterizedTypeReference<ResponseObject<List<Prod>>>() {
            });

        return responseObject.getData();
    }

    /**
     * fdeal-api) 주문완료시 필요한 상품정보 조회
     */
    public Map<Long, AdditionalOrderCompleteInfo> findAdditionalOrderCompleteInfoByProdNos(Set<Long> productNoSet) {
        if (CollectionUtils.isEmpty(productNoSet)) {
            log.warn("prodNoSet is Empty!");
            return Collections.emptyMap();
        }

        String param = productNoSet.stream()
            .filter(Objects::nonNull)
            .map(Object::toString)
            .collect(Collectors.joining(","));

        if (StringUtils.isEmpty(param)) {
            log.warn("prodNo param is Empty!");
            return Collections.emptyMap();
        }

        String url = PrdServiceHelper.makeUrlForCategoryByProdNo(param);

        ResponseObject<Map<Long, AdditionalOrderCompleteInfo>> responseObject = resourceClientWrapper.getForResponseObject(
            ApiType.PRODUCT.getId(), url, new ParameterizedTypeReference<ResponseObject<Map<Long, AdditionalOrderCompleteInfo>>>() {
            });

        return responseObject != null ? responseObject.getData() : Collections.emptyMap();
    }
}
