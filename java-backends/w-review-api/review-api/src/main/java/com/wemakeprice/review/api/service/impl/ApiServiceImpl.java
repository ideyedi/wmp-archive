package com.wemakeprice.review.api.service.impl;

import com.wemakeprice.green.web.client.model.ResponseObject;
import com.wemakeprice.review.api.apimodels.OptionDataDto;
import com.wemakeprice.review.api.constants.ResourceRouteName;
import com.wemakeprice.review.api.exception.SpecNotAllowException;
import com.wemakeprice.review.api.service.ApiService;
import com.wemakeprice.review.api.util.ReviewStringUtils;
import com.wemakeprice.review.common.ApiCallService;
import com.wemakeprice.review.common.exception.ApiCallException;
import com.wemakeprice.review.dto.model.OptionListParam;
import com.wemakeprice.review.dto.model.StopwordModel;
import com.wemakeprice.review.dto.model.front.OptionData;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ApiServiceImpl implements ApiService {

    private static final String ORDER_NO_PROP_NAME = "orderNo";

    @Autowired
    private ApiCallService resourceClient;

    @Override
    public List<StopwordModel> getWordBanList() {

        ResponseObject<Map<String, List<String>>> result = null;
        try {
            result = resourceClient.postForResponseObject(ResourceRouteName.FRONT
                    , null
                    , "/contents/banned/getCouchBannedList"
                    , new ParameterizedTypeReference<ResponseObject<Map<String, List<String>>>>() {
                    });
        } catch (ApiCallException ex) {
            /**
             * 금지어 서버가 이상이 있을 경우에도 일단 로그만 에러로 남기고 로직은 그대로 진행하도록 함.
             */
            log.error("ban word list get fail! api Message:{}", new String(ex.getResponseBody()));
        }

        Optional<ResponseObject<Map<String, List<String>>>> resultOpt = Optional.ofNullable(result);

        List<StopwordModel> stopWordModelList = resultOpt
                .map(ResponseObject::getData)
                .map(data -> data.get("keyword"))
                .map(keyword -> keyword.stream().map(stopWord -> new StopwordModel(stopWord)).collect(Collectors.toList()))
                .orElse(new ArrayList<>());

        return stopWordModelList;
    }

    @Override
    public OptionData getOptionData(OptionListParam optionListParam, boolean isIncludeTextOption) {
        Map<String, Long> param = new HashMap<>();
        param.put(ORDER_NO_PROP_NAME, optionListParam.getOrderNo());
        param.put("orderOptNo", optionListParam.getOrderOptNo());

        ResponseObject<OptionDataDto> responseObject = resourceClient.postForResponseObject(
                ResourceRouteName.SHIP
                , param
                , "/mypage/review/getOptData"
                , new ParameterizedTypeReference<ResponseObject<OptionDataDto>>() {
                });
        OptionDataDto optionDataDto = responseObject.getData();

        if (ObjectUtils.isEmpty(optionDataDto) || StringUtils.isEmpty(optionDataDto.getPartnerId())) {
            log.warn("partner info is not exist! orderNo:{}, orderOptNo:{}", optionListParam.getOrderNo(), optionListParam.getOrderOptNo());
            throw new SpecNotAllowException("판매자 정보가 없습니다. 관리자에게 문의 바랍니다.");
        }

        OptionData optionData = new OptionData();
        optionData.setCompanyId(optionDataDto.getPartnerId());
        optionData.setCompanyName(optionDataDto.getBusinessNm());
        optionData.setMainName(optionDataDto.getProdNm());
        optionData.setMId(optionDataDto.getMid());
        optionData.setOptNo(optionDataDto.getOptNo());
        optionData.setOptTitle(ReviewStringUtils.getFlattenOptionTitle(optionDataDto.getOrderOpt(),
                isIncludeTextOption));
        optionData.setProdNo(optionDataDto.getProdNo());
        optionData.setOptSelUseYn(optionDataDto.getOptSelUseYn());
        optionData.setOptTxtUseYn(optionDataDto.getOptTxtUseYn());

        return optionData;
    }
}
