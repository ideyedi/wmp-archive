package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.admin.CommunicationShop;
import com.wemakeprice.escrow.common.dto.admin.ExcelProd;
import com.wemakeprice.escrow.common.dto.admin.MngPaymentPolicy;
import com.wemakeprice.escrow.common.dto.admin.MngPgDivision;
import com.wemakeprice.escrow.common.dto.admin.MngPgMidManage;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethodTree;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicy;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyApply;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicySearch;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by shin on 2017. 3. 14..
 */
@EscrowMasterConnection
public interface AdminMapper {
    /**
     * 기본 분배율 조회
     * @param map
     * @return
     */
    List<MngPgDivision> selectPgDivision(Map map);

    /**
     * 기본 분배율 추가
     * @param mngPgDivision
     */
    int createPgDivision(MngPgDivision mngPgDivision);

    /**
     * 결제 수단별 관리 조회
     * @param map
     */
    List<PaymentMethod> selectPaymentMethod(Map map);

    /**
     * 결제 수단별 관리 조회 첫 뎁스(Tree)
     * @param map
     */
    List<PaymentMethodTree> selectPaymentMethodTreeDepth1(Map map);

    /**
     * 결제 수단별 관리 조회 두번째 뎁스(Tree)
     * @param map
     */
    List<PaymentMethodTree> selectPaymentMethodTreeDepth2(Map map);


    PaymentMethod selectMethodCd(Map map);

    /**
     * 카드 name 별 결제 수단 조회
     * @param map
     */
    List<PaymentMethod> selectCardName(Map map);

    /**
     * 결제 수단별 관리 조회
     * @param map
     */
    List<PaymentMethod> selectPaymentMethods(Map map);

    /**
     * 결제 수단별 전체 조회
     */
    List<PaymentMethod> selectAllPaymentMethod();

    /**
     * 결제 수단별 관리 조회
     */
    int selectSeqMaxNum();

    /**
     * 결제 수단별 관리 조회
     * @param paymentMethod
     */
    void createPaymentMethod(PaymentMethod paymentMethod);

    void updateUseNPgDivision(HashMap<String, Object> hashMap);

    void updatePgDivisionByDivSeq(MngPgDivision mngPgDivision);

    List<CommunicationShop> selectShopCode(String shopCd);

    List<MngPgDivision> selectPgTermDivision(HashMap<String, Object> hashMap);

    String getTermDivisionDuplicate(Map map);

    List<MngPgMidManage> getPgMidInfoList(Map map);

    int savePgMidInfo(MngPgMidManage mngPgMidManage);

}
