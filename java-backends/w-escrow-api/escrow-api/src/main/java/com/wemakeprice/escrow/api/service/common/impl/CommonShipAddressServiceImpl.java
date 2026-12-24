package com.wemakeprice.escrow.api.service.common.impl;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.core.gateway.ResourceClientWrapper;
import com.wemakeprice.escrow.api.service.common.CommonShipAddressService;
import com.wemakeprice.escrow.common.dto.common.ShipAddressDto;
import com.wemakeprice.escrow.common.dto.common.ShipAddressResponse;
import com.wemakeprice.escrow.common.dto.common.ShipAreaTypeResponse;
import com.wemakeprice.escrow.common.dto.response.ApiName;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.response.Parameter;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.escrow.common.util.OrderUtils;
import com.wemakeprice.green.web.client.ResourceClient;
import com.wemakeprice.green.web.client.ResourceClientException;
import com.wemakeprice.green.web.client.ResourceClientManager;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.green.web.client.model.ResponseObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static com.wemakeprice.escrow.common.Constants.ENG;
import static com.wemakeprice.escrow.common.Constants.KOR;
import static com.wemakeprice.escrow.common.Constants.NUM;
import static com.wemakeprice.escrow.common.Constants.RESPONSE_STATUS_A000;
import static com.wemakeprice.escrow.common.Constants.SHIP_AREA_TYPE_NORMAL;
import static com.wemakeprice.escrow.common.Constants.SPC_3;
import static com.wemakeprice.escrow.common.Constants.ZIPCODE_LENGTH;
import static com.wemakeprice.order.LogMarker.VALIDATION_FAIL;

/**
 * Created by leehs on 2018. 7.12
 */
@Slf4j
@RequiredArgsConstructor
@Service("CommonShipAddressService")
public class CommonShipAddressServiceImpl implements CommonShipAddressService {

    private final ResourceClientWrapper resourceClientWrapper;

    private final ResourceClientManager resourceClientManager;

    @Override
    public ShipAddressResponse getShipAddresses(long mid) {

        ShipAddressResponse shipAddressResponse = new ShipAddressResponse();
        if (mid != 0) {
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.set(WmpHeaderKey.MID, String.valueOf(mid));

            ResponseObject<ArrayList<ShipAddressDto>> responseObject = resourceClientWrapper.getForResponseObject("member",
                    ApiName.USER_SHIP_ADDRESSES_LIST_V2.getPath(),
                    httpHeaders,
                    new ParameterizedTypeReference<ResponseObject<ArrayList<ShipAddressDto>>>() {
                    });

            //받는사람이름 7자 이후 ... 처리
            responseObject.getData().stream().forEach(s ->
                    {
                        if (EscrowStringUtils.isNotEmpty(s.getReceiverName()) && s.getReceiverName().length() > 7) {
                            s.setExpReceiverName(s.getReceiverName().substring(0, 7) + "...");
                        } else {
                            s.setExpReceiverName(EscrowStringUtils.NVL(s.getReceiverName()));
                        }
                    }
            );

            shipAddressResponse.setShipAddressList(responseObject.getData());
            shipAddressResponse.setShipAddressListSize(String.valueOf(responseObject.getData().size()));
        }
        return shipAddressResponse;
    }

    /**
     * 배송지 등록
     *
     * @param mid
     * @param shipAddressDto
     * @return
     */
    @Override
    public long createShipAddress(long mid, ShipAddressDto shipAddressDto) {
        // 상세주소 개행문자(\r\n)는 Empty로 치환해서 수정
        shipAddressDto.setRoadNmAddr2(EscrowStringUtils.spaceEscape(shipAddressDto.getRoadNmAddr2()));
        shipAddressDto.setAddr2(EscrowStringUtils.spaceEscape(shipAddressDto.getAddr2()));

        if (EscrowStringUtils.isNotEmpty(shipAddressDto.getRoadNmAddr1()) && !shipAddressDto.getAddr2().equals(shipAddressDto.getRoadNmAddr2())) {
            log.info("배송지 등록(상세주소 상이) - addr2:{}, roadAddr2:{}", shipAddressDto.getAddr2(), shipAddressDto.getRoadNmAddr2());
            shipAddressDto.setRoadNmAddr2(shipAddressDto.getAddr2());
        }

        //등록 데이터 검증로직 추가
        this.validationShipAddrData(mid, shipAddressDto);

        ResponseObject<Long> responseObject;
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.set(WmpHeaderKey.MID, String.valueOf(mid));

        responseObject = resourceClientWrapper.postForResponseObject("member", shipAddressDto,
                ApiName.USER_SHIP_ADDRESS_CUD.getPath(),
                httpHeaders,
                new ParameterizedTypeReference<ResponseObject<Long>>() {
                });
        log.info("배송지 등록 Return - 배송지Seq: {}", responseObject.getData());
        return responseObject.getData();
    }

    /**
     * 배송지 등록 data validation check
     *
     * @param mid
     * @param shipAddressDto
     */
    private void validationShipAddrData(long mid, ShipAddressDto shipAddressDto) {
        //받는사람 자릿수체크
        if (!OrderUtils.isLengthCheck(shipAddressDto.getReceiverName(), 2, 20)) {
            log.info(VALIDATION_FAIL, "받는사람 자릿수체크 - receiverName={} ", shipAddressDto.getReceiverName());
            throw new InvalidRequestParameterException(EscrowApiResult.SHIPPING_ADDRESS_ERROR_CODE_9000, EscrowApiResult.SHIPPING_ADDRESS_ERROR_CODE_9000.getMessage());
        }
        //받는사람 입력가능문자 체크
        if (!OrderUtils.isPattern(shipAddressDto.getReceiverName(), KOR, ENG, NUM, SPC_3)) {
            log.info(VALIDATION_FAIL, "받는사람 입력가능문자 체크 - { ", shipAddressDto.getReceiverName(), " }");
            throw new InvalidRequestParameterException(EscrowApiResult.SHIPPING_ADDRESS_ERROR_CODE_9001, EscrowApiResult.SHIPPING_ADDRESS_ERROR_CODE_9001.getMessage());
        }

        //우편번호 널 체크
        if (EscrowStringUtils.isEmpty(shipAddressDto.getZipcode())) {
            log.info(VALIDATION_FAIL, "우편번호 null");
            throw new InvalidRequestParameterException(EscrowApiResult.SHIPPING_ADDRESS_ERROR_CODE_9002, EscrowApiResult.SHIPPING_ADDRESS_ERROR_CODE_9002.getMessage());
        }

        //연락처 자릿수체크
        if (!OrderUtils.isLengthCheck(shipAddressDto.getShipMobileNo().replaceAll("-", ""), 9, 12)) {
            log.info(VALIDATION_FAIL, "연락처 자릿수체크 - {} ", shipAddressDto.getShipMobileNo());
            throw new InvalidRequestParameterException(EscrowApiResult.SHIPPING_ADDRESS_ERROR_CODE_9003, EscrowApiResult.SHIPPING_ADDRESS_ERROR_CODE_9003.getMessage());
        }
        //연락처 입력가능문자 체크
        if (!OrderUtils.isPattern(shipAddressDto.getShipMobileNo().replaceAll("-", ""), NUM)) {
            log.info(VALIDATION_FAIL, "연락처 입력가능문자 체크 - {} ", shipAddressDto.getShipMobileNo());
            throw new InvalidRequestParameterException(EscrowApiResult.SHIPPING_ADDRESS_ERROR_CODE_9004, EscrowApiResult.SHIPPING_ADDRESS_ERROR_CODE_9004.getMessage());
        }

        //상세주소 자릿수체크
        if (!OrderUtils.isLengthCheck(shipAddressDto.getAddr2(), 1, 100)) {
            log.info(VALIDATION_FAIL, "상세주소 자릿수체크 - {} ", shipAddressDto.getAddr2());
            throw new InvalidRequestParameterException(EscrowApiResult.SHIPPING_ADDRESS_ERROR_CODE_9005, EscrowApiResult.SHIPPING_ADDRESS_ERROR_CODE_9005.getMessage());
        }
        //[ESCROW-778] 배송지 상세주소 입력가능문자 체크 제거 (운영 중 이슈 발생 시, 입력불가문자를 추가할 예정)
        if (OrderUtils.isLimitPattern(shipAddressDto.getAddr2())) {
            log.info(VALIDATION_FAIL, "배송지 상세주소 입력가능문자 체크 제거 - {} ", shipAddressDto.getAddr2());
            throw new InvalidRequestParameterException(EscrowApiResult.SHIPPING_ADDRESS_ERROR_CODE_9006, EscrowApiResult.SHIPPING_ADDRESS_ERROR_CODE_9006.getMessage());
        }
        // 도로명 주소가 존재할 경우 지번 상세주소와 도로명 상세주소가 일치 하지 않을 경우 예외처리
        if (EscrowStringUtils.isNotEmpty(shipAddressDto.getRoadNmAddr1()) && !(shipAddressDto.getAddr2().equals(shipAddressDto.getRoadNmAddr2()))) {
            log.info(VALIDATION_FAIL, "지번 상세주소와 도로명 상세주소가 일치 하지 않을 경우 예외처리 - {} ", shipAddressDto);
            throw new InvalidRequestParameterException(EscrowApiResult.SHIPPING_ADDRESS_ERROR_CODE_9007, EscrowApiResult.SHIPPING_ADDRESS_ERROR_CODE_9007.getMessage());
        }
    }

    /**
     * 배송지역 유형정보 조회
     * <p>
     * 일반/도서산간/제주
     *
     * @return user
     * @throws Exception
     */
    @Override
    public String getShipAreaType(long mid, String zipcode) {

        if (EscrowStringUtils.isEmpty(zipcode) || zipcode.length() > ZIPCODE_LENGTH) {
            return SHIP_AREA_TYPE_NORMAL;
        }

        String shipAreaType = SHIP_AREA_TYPE_NORMAL;
        ResourceClient resourceClientShipArea = resourceClientManager.getResourceClient("readTimeout5");

        List<Parameter> param = new ArrayList<>();
        param.add(Parameter.create("code", zipcode));

        try {

            if (EscrowStringUtils.isNotEmpty(zipcode)) {
                String shipAreaTypeCheckUrl = ApiName.CHECK_SHIP_AREA_TYPE.getPath() + EscrowStringUtils.makeQueryString(param);
                ResponseObject<ShipAreaTypeResponse> responseObject = resourceClientWrapper.getForResponseObject(resourceClientShipArea,"address", shipAreaTypeCheckUrl,
                        new ParameterizedTypeReference<ResponseObject<ShipAreaTypeResponse>>() {
                        });

                ShipAreaTypeResponse shipAreaTypeResponse = responseObject.getData();
                log.info("[getShipAreaType] 응답결과 shipAreaTypeResponse : {}, zipCode : {}", shipAreaTypeResponse, zipcode);

                if (EscrowStringUtils.isNotEmpty(shipAreaTypeResponse)) {
                    if (RESPONSE_STATUS_A000.equals(shipAreaTypeResponse.getResponseStatus().getCode())) {
                        // NORMAL, JEJU, REMOTE 중에 없으면 NORMAL 리턴
                        shipAreaType = shipAreaTypeResponse.getRemoteType();
                    } else {
                        // 임시 정상결과코드 아닌경우 오류로 로그 남김
                        log.warn("[getShipAreaType] 조회실패 shipAreaTypeResponse : {}, zipcode : {}", shipAreaTypeResponse, zipcode);
                    }
                } else {
                    log.error("[getShipAreaType] shipAreaTypeResponse is null: zipcode : {}", zipcode);
                }
            }
        } catch (ResourceClientException re) {
            log.error("[getShipAreaType] ResourceClientException zipCode={}", zipcode, re);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }

        return shipAreaType;
    }
}
