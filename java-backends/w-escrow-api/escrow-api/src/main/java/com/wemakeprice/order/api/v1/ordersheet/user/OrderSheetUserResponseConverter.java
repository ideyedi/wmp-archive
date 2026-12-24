package com.wemakeprice.order.api.v1.ordersheet.user;

import com.wemakeprice.escrow.common.dto.order.OrderMemberExtInfo;
import com.wemakeprice.escrow.common.dto.payment.MemberCashReceipt;
import com.wemakeprice.escrow.common.dto.payment.RecentlyMemberMethod;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.dto.user.UserPoint;
import com.wemakeprice.order.adaptor.v1.ordersheet.purchase.Refund;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.CashReceiptType;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.CashReceiptUsage;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.OrderSheetUserResponse;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.ParentMethodCd;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.UserClassifyType;
import com.wemakeprice.order.util.BooleanUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
public class OrderSheetUserResponseConverter {

    public OrderSheetUserResponse convert(
            User user,
            MemberCashReceipt memberCashReceipt,
            UserPoint userPoint,
            RecentlyMemberMethod recentlyMemberMethod,
            OrderMemberExtInfo orderMemberExtInfo) {

        OrderSheetUserResponse response = new OrderSheetUserResponse();

        if (userPoint != null) {
            response.setPoint(userPoint.getTotalPoint());
        }

        if (recentlyMemberMethod != null) {
            response.setRecentlyParentMethodCd(ParentMethodCd.from(recentlyMemberMethod.getParentMethodCd().name()));
            response.setRecentlyMethodCd(recentlyMemberMethod.getMethodCd());
        }

        if (user != null) {
            response.setMid(user.getMid());
            response.setReceiverName(user.getReceiverName());
            response.setShipMobileNo(user.getShipMobileNo());
            response.setMshipAddrSeq(user.getMshipAddrSeq());
            response.setBaseShipZipcode(user.getBaseShipZipcode());
            response.setBaseShipAddr1(user.getBaseShipAddr1());
            response.setBaseShipAddr2(user.getBaseShipAddr2());
            response.setBaseShipRoadNmAddr1(user.getBaseShipRoadNmAddr1());
            response.setBaseShipRoadNmAddr2(user.getBaseShipRoadNmAddr2());
            response.setBusinessMember(BooleanUtil.convertFromDBCode(user.getBusinessMember()));
            response.setMember(user.isMember());
            response.setRefundAccountBankOnly(user.isRefundAccountBankOnly());
            response.setRefund(createRefund(user));
            response.setPersonalOverseaNo(user.getPersonalOverseaNo());
            response.setMobile(user.getMobile());
            response.setMobile1(user.getMobile1());
            response.setMobile2(user.getMobile2());
            response.setMobile3(user.getMobile3());
            response.setUserName(user.getUserName());
            response.setUserType(user.getUserType());
            response.setEmail(user.getEmail());
            response.setAddr1(user.getAddr1());
            response.setAddr2(user.getAddr2());
            response.setRoadNmAddr1(user.getRoadNmAddr1());
            response.setRoadNmAddr2(user.getRoadNmAddr2());
            response.setZipCode(user.getZipcode());
            response.setCerticated(user.getIsCertificate() != null && user.getIsCertificate());
            response.setAdult(user.getIsAdult() != null && user.getIsAdult());
            response.setUserClassifyType(UserClassifyType.get(user.getUserClassify()));
            response.setSmsCert(user.getIsSmsCert() != null && user.getIsSmsCert());
        }

        if (orderMemberExtInfo != null) {
            response.setRecentlyShippingMsgCd(orderMemberExtInfo.getMetaField1());
            response.setRecentlyShippingMsg(orderMemberExtInfo.getMetaField2());
            response.setRecentlyShippingDoorAccess(orderMemberExtInfo.getMetaField3());
        }

        if (memberCashReceipt != null) {
            response.setRecentlyCashReceiptNo(memberCashReceipt.getCashReceiptNo());
            response.setRecentlyCashReceiptUsage(CashReceiptUsage.from(memberCashReceipt.getCashReceiptUsage()));
            response.setRecentlyCashReceiptType(CashReceiptType.from(memberCashReceipt.getCashReceiptType()));
        }

        String shipMobileNo = response.getShipMobileNo();
        if (shipMobileNo != null && shipMobileNo.contains("-")) {
            String[] split = shipMobileNo.split("-");
            response.setBaseMobile1(split.length > 0 ? split[0] : StringUtils.EMPTY);
            response.setBaseMobile2(split.length > 1 ? split[1] : StringUtils.EMPTY);
            response.setBaseMobile3(split.length > 2 ? split[2] : StringUtils.EMPTY);
        }

        return response;
    }

    private Refund createRefund(User user) {
        Refund refund = new Refund();
        refund.setRefundType(user.getRefundType());
        refund.setBankCode(user.getBankCode());
        refund.setBankName(user.getBankName());
        refund.setAccountNumber(user.getBankAccountNo());
        refund.setUserName(user.getUserName());
        return refund;
    }
}
