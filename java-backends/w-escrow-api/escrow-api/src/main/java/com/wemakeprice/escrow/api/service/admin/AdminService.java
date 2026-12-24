package com.wemakeprice.escrow.api.service.admin;

import com.wemakeprice.escrow.common.dto.admin.CommunicationShop;
import com.wemakeprice.escrow.common.dto.admin.MngPgDivision;
import com.wemakeprice.escrow.common.dto.admin.MngPgMidManage;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethodTree;
import com.wemakeprice.escrow.common.dto.admin.VbankFailListGetDto;
import com.wemakeprice.escrow.common.dto.admin.VbankFailListSetDto;

import java.util.List;

/**
 * Created by hoons on 2017. 3. 16..
 */
public interface AdminService {

    List<PaymentMethod> select(String paymentMethod) throws Exception;

    List<PaymentMethodTree> selectPaymentMethodTree(String paymentMethod) throws Exception;

    PaymentMethod selectMethodCd(String methodCd) throws Exception;

    List<PaymentMethod> selectCardName(String paymentMethod) throws Exception;

    List<PaymentMethod> selectPayment(List<String> paymentMethod) throws Exception;

    List<CommunicationShop> selectShopCode(String paymentMethod) throws Exception;

    int selectSeqMaxNum() throws Exception;

    void create(PaymentMethod paymentMethod) throws Exception;

    int createPgDivision(MngPgDivision mngPgDivision) throws Exception;

    void updateUseNPgDivision(String platform, String methodCd, String detailMethodNm,String useYn, String mngType) throws Exception;

    void updatePgDivisionByDivSeq(MngPgDivision mngPgDivision) throws Exception;

    List<MngPgDivision> selectPgDivision(int divSeq, String mngType, String applyStartDt, String applyEndDt, String platform, String methodCd, String useYn, int isPopup, String divNm) throws Exception;

    List<MngPgDivision> selectPgTermDivision(int divSeq, String mngType, String applyStartDt, String applyEndDt, String platform, String methodCd, String methodType, String searchType, String searchText, String useYn);

    String getTermDivisionDuplicate(String applyStartDt, String applyEndDt, String methodCd, String platform,String divSeq);

    List<MngPgMidManage> getPgMidInfoList(String pgKind) throws Exception;

    int savePgMidInfo(MngPgMidManage mngPgMidManage);

    List<VbankFailListGetDto> getVbankNotiFailList(VbankFailListSetDto vbankFailListSetDto) throws Exception;

}