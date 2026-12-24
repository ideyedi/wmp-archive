package com.wemakeprice.escrow.api.service.order.production;

import static com.wemakeprice.escrow.common.Constants.USER_TYPE_6;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.product.ApiRequestService;
import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.common.dto.order.JoinNonuserParam;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.user.BlackUserInfo;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.dto.user.UserStatus;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.crypto.CryptoService;
import com.wemakeprice.order.user.BlackUserFilter;
import java.text.MessageFormat;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Created by we on 2017- 11- 29.
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class OrderUserLogic {

    private final UserInfoService userInfoService;
    private final ApiRequestService apiRequestService;
    private final CryptoService cryptoService;
    private final BlackUserFilter blackUserFilter;

    /**
     * 1. 회원처리
     * 회원 / 비회원에 대한 처리
     * 비회원이면 회원API를 호출하여 비회원 mid를 신규로 생성한다.
     */
    public User userProcess(JoinNonuserParam joinNonuserParam, long mid) throws Exception {
        User user;
        if (joinNonuserParam != null && UserStatus.isNonUser(joinNonuserParam.getUserStatus())) {
            // 비회원 처리 mid
            if (mid != 0) {
                log.info("로그인 상태가 변경됨(비회원) joinNonuserParam={}", joinNonuserParam);
                throw new InvalidRequestParameterException(EscrowApiResult.LOG_OUT_USER, EscrowApiResult.LOG_OUT_USER.getMessage());
            }

            user = User.create(nonUser(joinNonuserParam), joinNonuserParam.getMobile(), joinNonuserParam.getUserName());
            user.setEmail(joinNonuserParam.getEmail()); // 이메일 설정
            user.setUserType(USER_TYPE_6);

        } else {
            if (mid == 0) {
                log.info("로그인 상태가 변경됨(회원) { joinNonuserParam.userStatus : N, mid == 0 }");
                throw new InvalidRequestParameterException(EscrowApiResult.LOG_OUT_USER, EscrowApiResult.LOG_OUT_USER.getMessage());
            }
            // user 검증
            user = verificationUser(mid);
        }
        return user;
    }

    /**
     * 회원 API를 호출하여 비회원을 신규로 생성한다.
     */
    private long nonUser(JoinNonuserParam joinNonuserParam) {
        return apiRequestService.getNonmember(joinNonuserParam);
    }

    /**
     * 회원일경우 쿠키에서 조회한 mid가 DB상에 정상으로 존재하는지 확인한다.
     */
    private User verificationUser(long mid) throws Exception {
        User user = userInfoService.findUserDetailForOrder(mid, "n");
        //해당 Mid가 DB에 미존재할경우
        if (user == null) {
            log.info(" - 해당 MID로 고객을 찾을수 없음 ... ");
            throw new InvalidRequestParameterException(EscrowApiResult.NOT_FIND_USER, EscrowApiResult.NOT_FIND_USER.getMessage());
        }

        //user_status(1:정상, 2:비번수정대기) 고객만 주문 가능함.
        if (user.getUserStatus() == null || !(user.getUserStatus() == 1 || user.getUserStatus() == 2)) {
            log.info(" - 고객상태가 주문불가능 상태 ... userStatus={}", user.getUserStatus());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5036, EscrowApiResult.ORDER_CREATE_ERROR_5036.getMessage());
        }

        // 블랙컨슈머 리스트가 있을 경우 구매제한 상태 인지 확인.
        if (!CollectionUtils.isEmpty(user.getBlackUserInfo())) {
            BlackUserInfo blackUser = blackUserFilter.filterPurchaseRestrict(user.getBlackUserInfo());
            if (blackUser != null && StringUtils.hasText(blackUser.getEndDate())) {
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5111, MessageFormat.format(EscrowApiResult.ORDER_CREATE_ERROR_5111.getMessage(), blackUser.getEndDate()));
            }
        }

        // user API에서 전달 받은 값 검증
        if (EscrowStringUtils.isNotEmpty(user.getMobile())) {
            if (cryptoService.encryptMobile(user.getMobile().replaceAll("-", "")).length() > 40) {
                log.info(" - 고객 휴대폰번호 이상 ... ");
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5115, EscrowApiResult.ORDER_CREATE_ERROR_5115.getMessage());
            }
        }
        return user;
    }
}
