package com.wemakeprice.escrow.api.bizmall;

import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
import com.wemakeprice.escrow.api.core.exception.CommonValidationException;
import com.wemakeprice.escrow.api.mapper.order.BizMallMapper;
import com.wemakeprice.escrow.api.mapper.order.CartSlaveMapper;
import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.common.dto.admin.MassEstimateOffer;
import com.wemakeprice.escrow.common.dto.bizmall.BulkQuoteRequest;
import com.wemakeprice.escrow.common.dto.bizmall.BulkQuoteResponse;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartRequest;
import com.wemakeprice.escrow.common.dto.cart.SearchType;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.util.OrderUtils;
import com.wemakeprice.green.crypto.CryptoService;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.cart.bundle.CartBundleService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.wemakeprice.escrow.common.Constants.ENG;
import static com.wemakeprice.escrow.common.Constants.KOR;
import static com.wemakeprice.escrow.common.Constants.NUM;
import static com.wemakeprice.escrow.common.Constants.SPC_3;

@RequiredArgsConstructor
@Component
public class BizMallService {

    private final CryptoService cryptoService;
    private final BizMallMapper bizMallMapper;
    private final CartSlaveMapper cartSlaveMapper;
    private final CartBundleService cartBundleService;
    private final UserInfoService userInfoService;

    public BulkQuoteResponse getBulkQuoteProducts(BulkQuoteRequest bulkQuoteRequest) {
        CartRequest cartRequest = CartRequest.create(bulkQuoteRequest.getMid(), UserAgentType.PC.name(), SearchType.CART);
        List<Cart> cartList = cartSlaveMapper.selectCartListFromCartSeq(bulkQuoteRequest.getMid(), bulkQuoteRequest.getCartSeq());
        User user = userInfoService.userInfo(bulkQuoteRequest.getMid());

        BulkQuoteResponse bulkQuoteResponse = new BulkQuoteResponse();
        bulkQuoteResponse.setBundles(cartBundleService.toBundle(cartRequest, cartList, user).getBundles());
        bulkQuoteResponse.setUser(user);
        return bulkQuoteResponse;
    }

    /**
     * 대량견적 신청 등록
     */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public int createMassEstimateOffer(MassEstimateOffer massEstimateOffer, long mid) {
        // 입력값 validation
        massEstimateOffer.setMid(mid);
        this.validationMassEstimateOffer(massEstimateOffer);

        // 대량견적 신청정보 저장 (연락처, 이메일 암호화)
        massEstimateOffer.setManagerMobile(cryptoService.encryptMobile(massEstimateOffer.getManagerMobile()));
        massEstimateOffer.setManagerEmail(cryptoService.encryptEmail(massEstimateOffer.getManagerEmail()));
        bizMallMapper.createMassEstimateOffer(massEstimateOffer);

        // 대량견적 신청 상품정보 저장
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("offerNo", massEstimateOffer.getOfferNo());
        paramMap.put("prodList", massEstimateOffer.getMassEstimateOfferProdList());

        return bizMallMapper.createMassEstimateOfferProd(paramMap);

    }

    /**
     * 대량견적 신청 입력값 validation check
     */
    private void validationMassEstimateOffer(MassEstimateOffer massEstimateOffer) {
        /** 담당자 성명 validation */
        // 널 체크
        if (StringUtils.isEmpty(massEstimateOffer.getManagerNm())) {
            String errorMessage = this.getErrorMessage(EscrowApiResult.ADMIN_CREATE_ERROR_1010, "담당자 성명");
            throw new CommonValidationException(EscrowApiResult.ADMIN_CREATE_ERROR_1010, errorMessage);
        }

        // 입력 가능 문자 체크 (한글, 영문, 숫자)
        if (!OrderUtils.isPattern(massEstimateOffer.getManagerNm(), KOR, ENG, NUM)) {
            String errorMessage = this.getErrorMessage(EscrowApiResult.ADMIN_CREATE_ERROR_1012, "담당자 성명");
            throw new CommonValidationException(EscrowApiResult.ADMIN_CREATE_ERROR_1012, errorMessage);
        }

        // 길이 체크
        if (!OrderUtils.isLengthCheck(massEstimateOffer.getManagerNm(), 1, 20)) {
            String errorMessage = this.getErrorMessage(EscrowApiResult.ADMIN_CREATE_ERROR_1011, "담당자 성명");
            throw new CommonValidationException(EscrowApiResult.ADMIN_CREATE_ERROR_1011, errorMessage);
        }

        /** 연락처 validation */
        // 널 체크
        if (StringUtils.isEmpty(massEstimateOffer.getManagerMobile())) {
            String errorMessage = this.getErrorMessage(EscrowApiResult.ADMIN_CREATE_ERROR_1010, "연락처");
            throw new CommonValidationException(EscrowApiResult.ADMIN_CREATE_ERROR_1010, errorMessage);
        }

        // 입력 가능 문자 체크 (숫자)
        if (!OrderUtils.isPattern(massEstimateOffer.getManagerMobile(), NUM)) {
            String errorMessage = this.getErrorMessage(EscrowApiResult.ADMIN_CREATE_ERROR_1012, "연락처");
            throw new CommonValidationException(EscrowApiResult.ADMIN_CREATE_ERROR_1012, errorMessage);
        }

        /** 이메일 validation */
        // 널 체크
        if (StringUtils.isEmpty(massEstimateOffer.getManagerEmail())) {
            String errorMessage = this.getErrorMessage(EscrowApiResult.ADMIN_CREATE_ERROR_1010, "이메일");
            throw new CommonValidationException(EscrowApiResult.ADMIN_CREATE_ERROR_1010, errorMessage);
        }

        // 길이 체크 (화면에서 50+50 체크하고 있고, '@'까지 101자리 체크)
        if (!OrderUtils.isLengthCheck(massEstimateOffer.getManagerEmail(), 1, 101)) {
            String errorMessage = this.getErrorMessage(EscrowApiResult.ADMIN_CREATE_ERROR_1011, "이메일");
            throw new CommonValidationException(EscrowApiResult.ADMIN_CREATE_ERROR_1011, errorMessage);
        }

        /** 참고사항 validation */
        if (StringUtils.isNotEmpty(massEstimateOffer.getOfferInfo())) {
            // 입력 가능 문자 체크 (한글, 영문, 숫자, 특수문자3안)
            if (!OrderUtils.isPattern(massEstimateOffer.getOfferInfo(), KOR, ENG, NUM, SPC_3)) {
                String errorMessage = this.getErrorMessage(EscrowApiResult.ADMIN_CREATE_ERROR_1012, "참고사항");
                throw new CommonValidationException(EscrowApiResult.ADMIN_CREATE_ERROR_1012, errorMessage);
            }

            // 길이 체크
            if (!OrderUtils.isLengthCheck(massEstimateOffer.getOfferInfo(), 1, 300)) {
                String errorMessage = this.getErrorMessage(EscrowApiResult.ADMIN_CREATE_ERROR_1011, "참고사항");
                throw new CommonValidationException(EscrowApiResult.ADMIN_CREATE_ERROR_1011, errorMessage);
            }
        }
    }

    private String getErrorMessage(EscrowApiResult escrowApiResult, String arg) {
        return escrowApiResult.getMessage(new String[] { arg });
    }
}