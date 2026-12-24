package com.wemakeprice.escrow.api.service.admin.impl;

import com.wemakeprice.escrow.api.mapper.order.AdminBizMallMapper;
import com.wemakeprice.escrow.api.service.admin.AdminBizMallService;
import com.wemakeprice.escrow.common.dto.admin.MassEstimateOffer;
import com.wemakeprice.escrow.common.dto.admin.MassEstimateOfferSearch;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.crypto.CryptoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created on 2019. 1. 30
 */
@Slf4j
@Service("AdminBizMallService")
public class AdminBizMallServiceImpl implements AdminBizMallService {

    @Autowired
    @SuppressWarnings("all")
    private AdminBizMallMapper adminBizMallMapper;

    @Autowired
    private CryptoService cryptoService;

    /**
     * 대량견적 신청 리스트 조회
     * @param massEstimateOfferSearch
     * @return
     * @throws Exception
     */
    @Override
    public List<MassEstimateOffer> getMassEstimateOfferList(MassEstimateOfferSearch massEstimateOfferSearch) throws Exception {
        List<MassEstimateOffer> massEstimateOfferList = adminBizMallMapper.selectMassEstimateOffer(massEstimateOfferSearch);
        // 연락처, 이메일 복호화
        massEstimateOfferList.forEach(p -> {
                p.setManagerMobile(EscrowStringUtils.phoneNumberHyphenAdd(cryptoService.decryptMobile(p.getManagerMobile()), "N"));
                p.setManagerEmail(cryptoService.decryptEmail(p.getManagerEmail()));
        });
        return massEstimateOfferList;
    }

    /**
     * 특정 대량견적 신청 정보 조회
     * @param offerNo
     * @return
     * @throws Exception
     */
    @Override
    public MassEstimateOffer getMassEstimateOffer(long offerNo) throws Exception {
        MassEstimateOfferSearch massEstimateOfferSearch = new MassEstimateOfferSearch();
        massEstimateOfferSearch.setSchOfferNo(offerNo);
        List<MassEstimateOffer> massEstimateOfferList = adminBizMallMapper.selectMassEstimateOffer(massEstimateOfferSearch);
        MassEstimateOffer massEstimateOffer = massEstimateOfferList.get(0);
        // 연락처, 이메일 복호화
        massEstimateOffer.setManagerMobile(EscrowStringUtils.phoneNumberHyphenAdd(cryptoService.decryptMobile(massEstimateOffer.getManagerMobile()), "N"));
        massEstimateOffer.setManagerEmail(cryptoService.decryptEmail(massEstimateOffer.getManagerEmail()));
        massEstimateOffer.setMassEstimateOfferProdList(adminBizMallMapper.selectMassEstimateOfferProd(offerNo));
        return massEstimateOffer;
    }

}