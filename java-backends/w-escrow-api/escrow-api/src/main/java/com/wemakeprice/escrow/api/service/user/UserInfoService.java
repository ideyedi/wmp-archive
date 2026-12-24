package com.wemakeprice.escrow.api.service.user;

import static com.wemakeprice.escrow.common.Constants.REFUND_TYPE_ACCOUNT;
import static com.wemakeprice.escrow.common.Constants.REFUND_TYPE_POINT;
import static com.wemakeprice.escrow.common.Constants.USER_TYPE_3;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.core.gateway.ResourceClientWrapper;
import com.wemakeprice.escrow.common.dto.payment.AccountAndRefundTypeParam;
import com.wemakeprice.escrow.common.dto.payment.AccountDto;
import com.wemakeprice.escrow.common.dto.payment.PointCertification;
import com.wemakeprice.escrow.common.dto.payment.Refund;
import com.wemakeprice.escrow.common.dto.response.ApiName;
import com.wemakeprice.escrow.common.dto.response.ApiType;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.response.Parameter;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.dto.user.UserAddressUpdateParam;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.web.client.ResourceClient;
import com.wemakeprice.green.web.client.ResourceClientException;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.green.web.client.model.ResponseObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Created by we on 2017- 3- 15.
 * 회원(member)관련 API
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class UserInfoService {

    private final ResourceClientWrapper resourceClientWrapper;
    private final ResourceClient resourceClient;


    /**
     * 고객정보 조회
     * user-api) 회원정보 조회 통합 버전
     */
    public User findUserDetailV2(long mid, String masking) {

        User user;
        try {
            List<Parameter> param = new ArrayList<>();
            param.add(Parameter.create("masking", masking));

            String userDetailV2Uri = ApiName.FIND_USER_DETAIL_V2.getPath() + "/" + mid + "/ship" + EscrowStringUtils.makeQueryString(param);

            ResponseObject<Map<String, User>> userObject = resourceClientWrapper.getForResponseObject(
                ApiType.MEMBER.getId(), userDetailV2Uri, new ParameterizedTypeReference<ResponseObject<Map<String, User>>>(){});

            user = userObject.getData().get("userDto");

        } catch (ResourceClientException e) {
            log.info("[GET_USER_INFO] userInfo error 발생", e);
            throw new ResourceClientException("getUserInfo error", e);
        } catch (Exception e) {
            log.info("[GET_USER_INFO] userInfo Exception error 발생", e);
            throw e;
        }

        return user;
    }

    /**
     * 회원정보 상세 조회(MasterDB)
     */
    @Deprecated
    public User findUserDetailForOrder(long mid, String masking) {
        List<Parameter> param = new ArrayList<>();
        param.add(Parameter.create("mid", mid));
        param.add(Parameter.create("masking", masking));

        String findUserDetailUrl = ApiName.ORDER_FIND_USER_DETAIL.getPath() + EscrowStringUtils.makeQueryString(param);

        // 회원상세정보조회.(master DB)
        ResponseObject<Map<String, User>> userObject = resourceClientWrapper.getForResponseObject(ApiType.MEMBER.getId(), findUserDetailUrl
            , new ParameterizedTypeReference<ResponseObject<Map<String, User>>>(){});

        return userObject.getData().get("userDto");
    }

    /**
     * 장바구니 조회, 주문서조회에서 회원정보 조회시 사용함.
     */
    public User userInfo(long mid) {

        // 회원일경우만 조회
        if (mid <= 0) {
            User user = new User();
            user.setMid(0L);
            user.setUserCertificateFlag(false);
            user.setCerticated(false);
            user.setRefundAccountBankOnly(true); // 비회원의 경우 환불 방법이 계좌 입금만 가능

            return user;
        }

        // 사용자 조회
        User user = this.findUserDetailV2(mid, "n");

        // 사업자회원여부판단
        if (user.getUserType() == USER_TYPE_3) {
            user.setBusinessMember("Y");
            if (StringUtils.hasText(user.getCompanyName())) {
                user.setUserName(user.getCompanyName());
            }
            user.setRefundAccountBankOnly(true); // 사업자회원의 경우 환불 방법이 계좌 입금만 가능
        } else {
            user.setBusinessMember("N");
            user.setRefundAccountBankOnly(false); // 일반회원은 계좌 입금만 가능이 N
        }

        // CI값 체크
        user.setUserCertificateFlag(StringUtils.hasText(user.getCertCoInfo()));

        // 인증여부 (추후 비지니스 회원 인증 여부까지 함께 판단해야함)
        user.setCerticated(user.getIsCertificate() != null && user.getIsCertificate());

        return user;
    }

    /**
     * 고객 기본 배송지 등록
     */
    public void commonUserAddress(UserAddressUpdateParam userAddressUpdateParam, long mid) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.set(WmpHeaderKey.MID, String.valueOf(mid));

        resourceClient.postForResponseObject(ApiType.MEMBER.getId(), userAddressUpdateParam, ApiName.COMMON_USER_ADDRESS.getPath()
            , httpHeaders,  new ParameterizedTypeReference<ResponseObject<String>>(){});

    }

    /**
     * 회원비밀번호에 대한 검증
     * // TODO: 2018- 1- 2 return값을 Map형식에서 Boolean형식으로 변경하는지 확인 필요 (김헌중K)
     */
    public boolean commonPasswordCheckValidPassword(PointCertification pointCertification, long dbMid) {
        try {
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.set(WmpHeaderKey.MID, String.valueOf(dbMid));

            ResponseObject<Map<String, Object>> userObject = resourceClientWrapper.postForResponseObject(ApiType.MEMBER.getId(), pointCertification
                , ApiName.USER_PASSWORD_VALID.getPath(), httpHeaders, new ParameterizedTypeReference<ResponseObject<Map<String, Object>>>() {});

            return (Boolean) userObject.getData().get("resultSet");

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 개인통관고유부호 업데이트
     */
    public String modifyPersonalOverseaNo(String personalOverseaNo,long dbMid) {
        try {
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.set(WmpHeaderKey.MID, String.valueOf(dbMid));

            Map<String, String> personalOverseaNoMap = new HashMap<>();
            personalOverseaNoMap.put("personalOverseaNo", personalOverseaNo);

            ResponseObject<String> userObject = resourceClientWrapper.postForResponseObject(ApiType.MEMBER.getId()
                , personalOverseaNoMap, ApiName.MODIFY_PERSONAL_OVERSEA_NO.getPath(),httpHeaders
                , new ParameterizedTypeReference<ResponseObject<String>>() {});

            return userObject.getData();

        } catch (Exception e) {
            log.error("개인통관고유부호 업데이트 오류", e);
            return "N";
        }
    }

    /**
     * 회원 환불계좌 정보와 환불수단 정보를 등록하며, 이미 등록 되어있을 경우에는 수정 한다.
     */
    public void addOrModifyAccountAndRefundType(User user, Refund refund) {
        try {
            // 검증이 완료 되면 등록을 위한 파라메터 구성을 한다
            AccountAndRefundTypeParam accountAndRefundTypeParam = new AccountAndRefundTypeParam();
            accountAndRefundTypeParam.setMid(user.getMid());
            accountAndRefundTypeParam.setRefundType(refund.getRefundType());

            switch (refund.getRefundType()) {
                case REFUND_TYPE_ACCOUNT:
                    AccountDto accountDto = refund.getAccountDto();

                    accountAndRefundTypeParam.setSetAccount(true);
                    accountAndRefundTypeParam.setBankCode(accountDto.getBankCode());
                    accountAndRefundTypeParam.setBankName(accountDto.getBankName());
                    accountAndRefundTypeParam.setAccountNumber(accountDto.getAccountNumber());
                    accountAndRefundTypeParam.setUserName(accountDto.getUserName());
                    break;

                case REFUND_TYPE_POINT:
                    accountAndRefundTypeParam.setSetAccount(false);
                    break;

                default:
                    return;
            }

            // 환불 수단 등록 및 수정
            addOrModifyAccountAndRefundType(accountAndRefundTypeParam);

        } catch (Exception e) {
            log.info(" - 환불수단 등록 실패");
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5095, EscrowApiResult.ORDER_CREATE_ERROR_5095.getMessage());
        }
    }

    private void addOrModifyAccountAndRefundType(AccountAndRefundTypeParam accountAndRefundTypeParam) {
        resourceClientWrapper.postForResponseObject(
            ApiType.MEMBER.getId(), accountAndRefundTypeParam, ApiName.MODIFY_ACCOUNT_AND_REFUND_TYPE.getPath()
            , new ParameterizedTypeReference<ResponseObject>(){}
        );
    }
}
