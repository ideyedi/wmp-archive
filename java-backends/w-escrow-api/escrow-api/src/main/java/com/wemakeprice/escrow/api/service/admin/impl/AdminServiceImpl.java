package com.wemakeprice.escrow.api.service.admin.impl;

import com.google.common.collect.Maps;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.mapper.order.AdminMapper;
import com.wemakeprice.escrow.api.mapper.order.AdminSlaveMapper;
import com.wemakeprice.escrow.api.service.admin.AdminService;
import com.wemakeprice.escrow.common.dto.admin.CommunicationShop;
import com.wemakeprice.escrow.common.dto.admin.MngPgDivision;
import com.wemakeprice.escrow.common.dto.admin.MngPgMidManage;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethodTree;
import com.wemakeprice.escrow.common.dto.admin.VbankFailListGetDto;
import com.wemakeprice.escrow.common.dto.admin.VbankFailListSetDto;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.crypto.CryptoService;
import com.wemakeprice.green.util.WmpMaskingUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by hoons on 2017. 3. 16..
 */
@Slf4j
@Service("AdminService")
public class AdminServiceImpl implements AdminService {


    @Autowired
    @SuppressWarnings("all")
    private AdminMapper adminMapper;

    @Autowired
    @SuppressWarnings("all")
    private AdminSlaveMapper adminSlaveMapper;

    @Autowired
    private CryptoService cryptoService;

    @Override
    public int createPgDivision(MngPgDivision mngPgDivision) {
        return adminMapper.createPgDivision(mngPgDivision);
    }

    @Override
    public void updateUseNPgDivision(String platform, String methodCd, String detailMethodNm, String useYn, String mngType) {
        HashMap<String, Object> useNPgDivisionParams = Maps.newHashMap();
        useNPgDivisionParams.put("useYn", useYn);
        useNPgDivisionParams.put("platform", platform);
        useNPgDivisionParams.put("methodCd", methodCd);
        useNPgDivisionParams.put("detailMethodNm", detailMethodNm);
        useNPgDivisionParams.put("mngType", mngType);

        adminMapper.updateUseNPgDivision(useNPgDivisionParams);
    }
    @Override
    public void updatePgDivisionByDivSeq(MngPgDivision mngPgDivision) {
        adminMapper.updatePgDivisionByDivSeq(mngPgDivision);
    }


    public List<PaymentMethod> select(String paymentMethod) {
        Map<String, Object> paymentMethodParams = Maps.newHashMap();
        paymentMethodParams.put("parentMethodCd", paymentMethod);

        return adminMapper.selectPaymentMethod(paymentMethodParams);
    }

    public List<PaymentMethodTree> selectPaymentMethodTree(String paymentMethod) {
        Map<String, Object> parentMethodParams = Maps.newHashMap();
        parentMethodParams.put("parentMethodCd", paymentMethod);

        List<PaymentMethodTree> result = adminMapper.selectPaymentMethodTreeDepth1(parentMethodParams);
        result.addAll(adminMapper.selectPaymentMethodTreeDepth2(parentMethodParams));
        return result;
    }

    public PaymentMethod selectMethodCd(String methodCd) {
        Map<String, Object> methodParams = Maps.newHashMap();
        methodParams.put("methodCd", methodCd);

        return adminMapper.selectMethodCd(methodParams);
    }

    public List<PaymentMethod> selectCardName(String cardName) {
        Map<String, Object> cardNameParams = Maps.newHashMap();
        cardNameParams.put("cardName", cardName + "%");

        return adminMapper.selectCardName(cardNameParams);
    }

    public List<PaymentMethod> selectPayment(List<String> paymentMethod) {
        Map<String, Object> paymentMethodParams = Maps.newHashMap();
        paymentMethodParams.put("paymentMethod", paymentMethod);

        return adminMapper.selectPaymentMethods(paymentMethodParams);
    }

    @Override
    public int selectSeqMaxNum() {
        return adminMapper.selectSeqMaxNum();
    }

    @Override
    public List<MngPgDivision> selectPgDivision(int divSeq, String mngType, String applyStartDt, String applyEndDt, String platform, String methodCd, String useYn, int isPopup, String divNm) {
        Map<String, Object> pgDivisionParams = Maps.newHashMap();
        pgDivisionParams.put("divSeq", divSeq);
        pgDivisionParams.put("mngType", mngType);
        pgDivisionParams.put("applyStartDt", applyStartDt);
        pgDivisionParams.put("applyEndDt", applyEndDt);
        pgDivisionParams.put("platform", platform);
        pgDivisionParams.put("methodCd", methodCd);
        pgDivisionParams.put("useYn", useYn);
        pgDivisionParams.put("isPopup", isPopup);
        pgDivisionParams.put("divNm", divNm);

        List<MngPgDivision> results = adminMapper.selectPgDivision(pgDivisionParams);

        List<MngPgDivision> newResults = new ArrayList<>();
        for(MngPgDivision mngPgDivision : results){
            if(mngPgDivision.getMethodCd() == null) {
                newResults.add(mngPgDivision);
                continue;
            }
            if(mngPgDivision.getParentMethodCd().equals("EASY")){
                mngPgDivision.setMethodNm(ParentMethodCd.getPaymentMethod("EASY").getViewName());
            }else{
                mngPgDivision.setMethodNm(ParentMethodCd.getPaymentMethod(mngPgDivision.getMethodCd()).getViewName());
            }

            newResults.add(mngPgDivision);
        }

        return newResults;
    }

    @Override
    public void create(PaymentMethod paymentMethod) {
        adminMapper.createPaymentMethod(paymentMethod);
    }

    @Override
    public List<MngPgDivision> selectPgTermDivision(int divSeq, String mngType, String applyStartDt, String applyEndDt, String platform, String methodCd, String methodType, String searchType, String searchText, String useYn) {
        HashMap<String, Object> pgTermDivision = Maps.newHashMap();
        pgTermDivision.put("divSeq", divSeq);
        pgTermDivision.put("mngType", mngType);
        pgTermDivision.put("applyStartDt", applyStartDt != null ? applyStartDt + " 00:00:00" : null);
        pgTermDivision.put("applyEndDt", applyEndDt != null ? applyEndDt + " 23:59:59" : null);
        pgTermDivision.put("platform", platform);
        pgTermDivision.put("methodCd", methodCd);
        pgTermDivision.put("methodType", methodType);
        pgTermDivision.put("searchType", searchType);
        pgTermDivision.put("searchText", searchText);
        pgTermDivision.put("useYn", useYn);

        return adminMapper.selectPgTermDivision(pgTermDivision);
    }

    @Override
    public String getTermDivisionDuplicate(String applyStartDt, String applyEndDt, String methodCd, String platform,String divSeq) {
        Map<String, Object> termDivisionParams = Maps.newHashMap();
        termDivisionParams.put("applyStartDt", applyStartDt);
        termDivisionParams.put("applyEndDt", applyEndDt);
        termDivisionParams.put("platform", platform);
        termDivisionParams.put("methodCd", methodCd);
        termDivisionParams.put("divSeq", divSeq);

        return adminMapper.getTermDivisionDuplicate(termDivisionParams);
    }

    @Override
    public List<CommunicationShop> selectShopCode(String shopCd) {
        return adminMapper.selectShopCode(shopCd);
    }

    @Override
    public List<MngPgMidManage> getPgMidInfoList(String pgKind) {
        Map<String, Object> mngPgMidManageParams = Maps.newHashMap();
        mngPgMidManageParams.put("pgKind", pgKind);

        return adminMapper.getPgMidInfoList(mngPgMidManageParams);
    }

    @Override
    public int savePgMidInfo(MngPgMidManage mngPgMidManage) {
        return adminMapper.savePgMidInfo(mngPgMidManage);
    }

    public List<VbankFailListGetDto> getVbankNotiFailList(VbankFailListSetDto vbankFailListSetDto) {

        long diffDay = DateTimeUtils.getDiffDays(vbankFailListSetDto.getSchStartDt().replaceAll("-", ""), vbankFailListSetDto.getSchEndDt().replaceAll("-", ""));
        // 시작일이 종료일 클경우
        if(diffDay < 0) {
            throw new InvalidRequestParameterException(EscrowApiResult.START_DATE_IS_GREATER_THAN_END_DATE, EscrowApiResult.START_DATE_IS_GREATER_THAN_END_DATE.getMessage());
        }
        // 날짜 범위가 6개월이 초과시
        else if(diffDay > 183) {
            throw new InvalidRequestParameterException(EscrowApiResult.DATE_RANGE_6_MONTH_OVER, EscrowApiResult.DATE_RANGE_6_MONTH_OVER.getMessage());
        }

        List<VbankFailListGetDto> vbankNotiFailList = adminSlaveMapper.selectVbankNotiFailList(vbankFailListSetDto);

        //구매자명, 구매자휴대폰 복호화
        for(VbankFailListGetDto vbankFailList : vbankNotiFailList) {
            vbankFailList.setBuyerPhone(EscrowStringUtils.phoneNumberHyphenAdd(cryptoService.decryptMobile(vbankFailList.getBuyerPhone()), "Y"));
            vbankFailList.setBuyerNm(WmpMaskingUtils.maskingUserName(cryptoService.decryptName(vbankFailList.getBuyerNm())));
        }

        return vbankNotiFailList;
    }

}