package com.wemakeprice.escrow.api.service.notification.impl;

import static com.wemakeprice.escrow.api.service.notification.NotificationUtils.getDateFormat;
import static com.wemakeprice.escrow.api.service.notification.NotificationUtils.getParentMethodName;
import static com.wemakeprice.escrow.api.service.notification.NotificationUtils.getPriceFormat;
import static com.wemakeprice.escrow.api.service.notification.NotificationUtils.getProdName;
import static com.wemakeprice.escrow.api.service.notification.NotificationUtils.getTotalProdCount;
import static com.wemakeprice.escrow.common.dto.notification.NotificationConstants.SERVICE_ESCROW_API;

import com.wemakeprice.escrow.api.mapper.order.MessageMailMapper;
import com.wemakeprice.escrow.api.service.notification.Notifier;
import com.wemakeprice.escrow.api.service.order.product.ApiRequestService;
import com.wemakeprice.escrow.api.service.partner.PartnerService;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.notification.MailInfo;
import com.wemakeprice.escrow.common.dto.notification.MailTemplateType;
import com.wemakeprice.escrow.common.dto.notification.NotificationType;
import com.wemakeprice.escrow.common.dto.notification.ResponseMessageMail;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.partner.DealPartnerInfoDto;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.common.dto.response.ApiName;
import com.wemakeprice.escrow.common.dto.response.ApiType;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.dto.user.UserStatus;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.crypto.CryptoService;
import com.wemakeprice.green.util.WmpMaskingUtils;
import com.wemakeprice.green.web.client.ResourceClient;
import com.wemakeprice.green.web.client.header.WmpAppName;
import com.wemakeprice.green.web.client.model.ResponseObject;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

@Slf4j
@RequiredArgsConstructor
@Service
public class MailNotifier implements Notifier {

    private final MessageMailMapper messageMailMapper;
    private final ResourceClient resourceClient;
    private final CryptoService cryptoService;
    private final ApiRequestService apiRequestService;
    private final PartnerService partnerService;

    @Override
    public void send(NotificationType notificationType, PaymentOrder paymentOrder, String sendTo, StringBuilder logInfoStr) {
        MailTemplateType mailTemplate = getMailTemplate(notificationType, paymentOrder);
        if (mailTemplate == null) {
            logInfoStr.append("\nmailTemplate is null");
            return;
        }
        logInfoStr.append("\nmailTemplate : ").append(mailTemplate).append("(").append(mailTemplate.getCode()).append(")");

        // 메일 주소조회
        long mid = paymentOrder.getPurchase().getMid();
        sendTo = StringUtils.isEmpty(sendTo) ? getMailAddress(mid, notificationType) : sendTo;
        if (StringUtils.isEmpty(sendTo)) {
            logInfoStr.append("\nerror : email Address is empty mid[").append(mid).append("]");
            return;
        }

        MailInfo mailInfo = getMailInfo(paymentOrder, mailTemplate, sendTo);
        if (mailInfo == null) {
            logInfoStr.append(" - 메일정보 설정 실패");
            return;
        }
        logInfoStr.append("\nmailInfo : ").append(mailInfo);

        // 메일 전송
        try {
            @SuppressWarnings("unchecked")
            ResponseObject<ResponseMessageMail> response = resourceClient.postForResponseObject(ApiType.MAIL.getId(), mailInfo
                , ApiName.SEND_MAIL.getPath(), new ParameterizedTypeReference<ResponseObject<ResponseMessageMail>>() {});
            logInfoStr.append("\nMail response.getData() : ").append(response.getData().toString());

        } catch (Exception e) {
            logInfoStr.append("\n- send mail error : ").append(ExceptionUtils.getStackTrace(e));
        }
    }

    /**
     * 메일 템플릿 가져오기
     */
    private MailTemplateType getMailTemplate(NotificationType notificationType, PaymentOrder paymentOrder) {
        boolean isNoMember = UserStatus.isNonUser(paymentOrder.getPurchase().getNonmemberOrderYn());
        boolean isVBank = ParentMethodCd.VBANK.equals(paymentOrder.getPayment().getParentMethodCd());
        boolean isTicketProd = paymentOrder.hasTicketOrLocalProduct();
        boolean isWStyle = WmpAppName.W_Style.equals(paymentOrder.getPurchase().getAppNm());

        return MailTemplateType.from(notificationType, isNoMember, isVBank, isTicketProd, isWStyle);
    }

    private String getMailAddress(long mid, NotificationType notificationType) {

        // 발송유형이 입금확인/입금만료일경우 고객정보 조회
        if (!NotificationType.isVBank(notificationType)) {
            return "";
        }

        // 구매자정보 조회 : 개인정보 마스킹 여부 (n = 개인정보 마스킹 해제)
        User user = apiRequestService.getUser(mid);
        return user == null ? "" : user.getEmail();
    }

    /**
     * 메일정보 설정
     */
    private MailInfo getMailInfo(PaymentOrder paymentOrder, MailTemplateType mailTemplate, String sendTo) {

        try {
            Purchase purchase = paymentOrder.getPurchase();

            MailInfo mailInfo = new MailInfo();
            // 서비스명
            mailInfo.setService(SERVICE_ESCROW_API);
            // 템플릿 이름
            mailInfo.setTemplateCode(mailTemplate.getCode());
            // 보낼 메일주소
            mailInfo.setEmail(sendTo);
            // 메일받는사람 이름
            mailInfo.setName(WmpMaskingUtils.maskingUserName(cryptoService.decryptName(purchase.getBuyerNm())));
            // 메일받는사람 회원 id
            mailInfo.setMid(String.valueOf(purchase.getMid()));
            mailInfo.setTags(getMailTags(paymentOrder, mailTemplate));

            return mailInfo;

        } catch (Exception e) {
            log.error(" - 메일정보 설정 실패", e);
            return null;
        }
    }

    private List<String> getMailTags(PaymentOrder paymentOrder, MailTemplateType mailTemplate) {
        Purchase purchase = paymentOrder.getPurchase();
        Payment payment = paymentOrder.getPayment();
        PaymentSeed paymentSeed = paymentOrder.getPaymentSeed();
        List<Bundle> bundleList = paymentOrder.getBundleList();

        int tagIndex = 0;
        List<String> tags = new ArrayList<>();
        switch (mailTemplate) {
            // 비회원 주문 완료 : ORDER_COMPLETED_BE_00035_MAIL
            case NOMEMBER_ORDER_COMPLETE: {
                /* 기본정보 [$_TAG1_$] ~ [$_TAG3_$]*/
                tagIndex = setBasicInfo(purchase, tags, tagIndex);

                /* 상품정보 */
                // 상품명 [$_TAG4_$]
                tags.add(tagIndex++, getProdName(paymentOrder));
                // 총 상품건수 [$_TAG5_$]
                tags.add(tagIndex++, getTotalProdCount(bundleList));

                /* 결제금액정보 [$_TAG6_$] ~ [$_TAG9_$]*/
                tagIndex = setPriceInfo(paymentOrder, purchase, tags, tagIndex);

                /* 배송지 정보 [$_TAG10_$] ~ [$_TAG15_$]*/
                tagIndex = setShippingInfo(paymentOrder, tags, tagIndex);

                /* 판매자 정보 [$_TAG16_$] ~ [$_TAG22_$]*/
                setPartnerInfo(paymentOrder, tags, tagIndex);
            }
            break;

            // 비회원 무통장 입금 완료 : ORDER_COMPLETED_OK_BE_00033_MAIL
            case NOMEMBER_VBANK_COMPLETE: {
                /* 기본정보 [$_TAG1_$] ~ [$_TAG3_$]*/
                tagIndex = setBasicInfo(purchase, tags, tagIndex);

                /* 상품정보 */
                // 상품명 [$_TAG4_$]
                tags.add(tagIndex++, getProdName(paymentOrder));
                // 총 상품건수 [$_TAG5_$]
                tags.add(tagIndex++, getTotalProdCount(bundleList));

                /* 결제금액정보 [$_TAG6_$] ~ [$_TAG9_$]*/
                tagIndex = setPriceInfo(paymentOrder, purchase, tags, tagIndex);

                /* 무통장 입금확인 */
                // 입금 은행정보 [$_TAG10_$]
                String bankNm = messageMailMapper.selectPaymentMethod(payment.getParentMethodCd().getName(), payment.getMethodCd()).getMethodNm();
                tags.add(tagIndex++, bankNm + " " + payment.getVbankNo());
                // 입금할 금액 [$_TAG11_$]
                tags.add(tagIndex++, getPriceFormat(paymentSeed.getPgAmount()));
                // 입금자명 [$_TAG12_$]
                tags.add(tagIndex++, payment.getVbankRemitterNm());

                /* 배송지 정보 [$_TAG13_$] ~ [$_TAG18_$]*/
                tagIndex = setShippingInfo(paymentOrder, tags, tagIndex);

                /* 판매자 정보 [$_TAG19_$] ~ [$_TAG25_$]*/
                setPartnerInfo(paymentOrder, tags, tagIndex);
            }
            break;

            // 무통장 주문시 입금 요청(비회원/회원) : ORDER_DPAYMENT_BE_00031_MAIL / ORDER_DPAYMENT_00040_MAIL
            case NOMEMBER_VBANK_ORDER:
            case MEMBER_VBANK_ORDER: {
                /* 기본정보 [$_TAG1_$] ~ [$_TAG3_$]*/
                tagIndex = setBasicInfo(purchase, tags, tagIndex);

                /* 무통장입금정보 [$_TAG4_$] ~ [$_TAG7_$]*/
                tagIndex = setVBankInfo(payment, paymentSeed, tags, tagIndex);

                /* 상품정보 */
                // 상품명 [$_TAG8_$]
                tags.add(tagIndex++, getProdName(paymentOrder));
                // 총 상품건수 [$_TAG9_$]
                tags.add(tagIndex++, getTotalProdCount(bundleList));

                /* 판매자 정보 [$_TAG10_$] ~ [$_TAG16_$]*/
                setPartnerInfo(paymentOrder, tags, tagIndex);
            }
            break;

            // 무통장 입금기한 만료(비회원/회원) : ORDER_CANCEL_BE_00037_MAIL / ORDER_CANCEL_00036_MAIL
            case NOMEMBER_VBANK_EXPIRED:
            case MEMBER_VBANK_EXPIRED: {
                /* 기본정보 [$_TAG1_$] ~ [$_TAG3_$]*/
                tagIndex = setBasicInfo(purchase, tags, tagIndex);

                /* 상품정보 */
                // 상품명 [$_TAG4_$]
                tags.add(tagIndex++, getProdName(paymentOrder));
                // 총 상품건수 [$_TAG5_$]
                tags.add(tagIndex++, getTotalProdCount(bundleList));

                /* 판매자 정보 [$_TAG6_$] ~ [$_TAG12_$]*/
                setPartnerInfo(paymentOrder, tags, tagIndex);
            }
            break;

            case MEMBER_ORDER_COMPLETE:
            case MEMBER_VBANK_COMPLETE:
            case MEMBER_ORDER_COMPLETE_TICKET:
            case MEMBER_VBANK_COMPLETE_TICKET:
            case MEMBER_ORDER_COMPLETE_WSTYLE: {
                /* 기본정보 [$_TAG1_$] ~ [$_TAG2_$]*/
                tagIndex = setBasicInfo(purchase, tags, tagIndex);

                /* 상품정보 */
                // 상품명 [$_TAG3_$]
                tags.add(tagIndex++, getProdName(paymentOrder));
                // 총 상품건수 [$_TAG4_$]
                tags.add(tagIndex++, getTotalProdCount(bundleList));

                /* 결제금액정보 */
                // 총 상품금액 [$_TAG5_$]
                tags.add(tagIndex++, getPriceFormat(purchase.getTotProdPrice()));
                // 총 배송비 [$_TAG6_$]
                tags.add(tagIndex++, getPriceFormat(purchase.getTotShipPrice()));
                // 할인 금액( 상품할인 + 배송비할인 + 장바구니할인) [$_TAG7_$]
                tags.add(tagIndex++, getPriceFormat(purchase.getTotProdDiscount() + purchase.getTotShipDiscount() + purchase.getCartDiscountPrice()));
                // 포인트 결제액 [$_TAG8_$]
                tags.add(tagIndex++, getPriceFormat(purchase.getPointPaymentPrice()));
                // 총 결제 금액 [$_TAG9_$]
                tags.add(tagIndex++, getPriceFormat(purchase.getPgPaymentPrice()));
                // 결제수단 [$_TAG10_$]
                tags.add(tagIndex++, getParentMethodName(paymentOrder));

                // 무통장입금완료
                if (MailTemplateType.MEMBER_VBANK_COMPLETE.equals(mailTemplate) || MailTemplateType.MEMBER_VBANK_COMPLETE_TICKET.equals(mailTemplate)) {
                    /* 입금 정보 */
                    String bankNm = messageMailMapper.selectPaymentMethod(payment.getParentMethodCd().getName(), payment.getMethodCd()).getMethodNm();
                    // 입금 은행정보
                    tags.add(tagIndex++, bankNm + " " + payment.getVbankNo());
                    // 입금할 금액
                    tags.add(tagIndex++, getPriceFormat(paymentSeed.getPgAmount()));
                    // 입금자명
                    tags.add(tagIndex++, payment.getVbankRemitterNm());
                }

                /* 배송지 정보 */
                // 티켓상품 주문시 배송지 정보 제외, 일반주문만 적용
                switch (mailTemplate) {
                    case MEMBER_ORDER_COMPLETE_TICKET:
                    case MEMBER_VBANK_COMPLETE_TICKET:
                        ShippingAddress shippingAddress = paymentOrder.getShippingAddress();
                        // 받는사람
                        tags.add(tagIndex++, WmpMaskingUtils.maskingUserName(shippingAddress.getReceiverName()));
                        // 연락처
                        if (paymentOrder.isGiftBySNS()) { // 선물하기 SNS로 전달한 경우
                            tags.add(tagIndex++, "SNS로 전달");
                        } else {
                            tags.add(tagIndex++, WmpMaskingUtils.maskingPhone(EscrowStringUtils.phoneNumberHyphenAdd(shippingAddress.getPhone(), "N")));
                        }
                        break;

                    default:
                        tagIndex = setShippingInfo(paymentOrder, tags, tagIndex);
                        break;
                }

                /* 판매자 정보 */
                setPartnerInfo(paymentOrder, tags, tagIndex);
            }
            break;

            default: break;
        }
        return tags;
    }

    /**
     * 기본 정보 셋팅
     */
    private int setBasicInfo(Purchase purchase, List<String> tags, int tagIndex) {
        // 주문일시 [$_TAG1_$]
        tags.add(tagIndex++, getDateFormat(purchase.getOrderDt()));
        // 구매번호 [$_TAG2_$]
        tags.add(tagIndex++, String.valueOf(purchase.getPurchaseNo()));

        if (UserStatus.isNonUser(purchase.getNonmemberOrderYn())) { // 비회원 일 경우
            // 휴대폰번호 [$_TAG3_$]
            tags.add(tagIndex++, WmpMaskingUtils.maskingPhone(cryptoService.decryptMobile(purchase.getBuyerPhone())));
        }
        return tagIndex;
    }

    /**
     * 결제 금액 정보 셋팅
     */
    private int setPriceInfo(PaymentOrder paymentOrder, Purchase purchase, List<String> tags, int tagIndex) {
        // 총 상품금액 [$_TAG1_$]
        tags.add(tagIndex++, getPriceFormat(purchase.getTotProdPrice()));
        // 총 배송비 [$_TAG2_$]
        tags.add(tagIndex++, getPriceFormat(purchase.getTotShipPrice()));
        // 총 결제 금액 [$_TAG3_$]
        tags.add(tagIndex++, getPriceFormat(purchase.getPgPaymentPrice()));
        // 결제수단 [$_TAG4_$]
        tags.add(tagIndex++, getParentMethodName(paymentOrder));
        return tagIndex;
    }

    /**
     * 무통장 입금 정보 셋팅
     */
    private int setVBankInfo(Payment payment, PaymentSeed paymentSeed, List<String> tags, int tagIndex) {
        String bankNm = messageMailMapper.selectPaymentMethod(payment.getParentMethodCd().getName(), payment.getMethodCd()).getMethodNm();
        // 입금 은행정보 [$_TAG1_$]
        tags.add(tagIndex++, bankNm + " " + payment.getVbankNo());
        // 입금할 금액 [$_TAG2_$]
        tags.add(tagIndex++, getPriceFormat(paymentSeed.getPgAmount()));
        // 입금자명 [$_TAG3_$]
        tags.add(tagIndex++, payment.getVbankRemitterNm());
        // 입금기한 [$_TAG4_$]
        tags.add(tagIndex++, getDateFormat(payment.getVbankExpireDt()));
        return tagIndex;
    }


    /**
     * 배송지 정보 셋팅
     */
    private int setShippingInfo(PaymentOrder paymentOrder, List<String> tags, int tagIndex) {
        ShippingAddress shippingAddress = paymentOrder.getShippingAddress();
        // 받은사람 [$_TAG1_$]
        tags.add(tagIndex++, WmpMaskingUtils.maskingUserName(shippingAddress.getReceiverName()));
        // 연락처 [$_TAG2_$]
        tags.add(tagIndex++, WmpMaskingUtils.maskingPhone(EscrowStringUtils.phoneNumberHyphenAdd(shippingAddress.getPhone(), "N")));
        // 우편번호 [$_TAG3_$]
        tags.add(tagIndex++, shippingAddress.getZipcode());
        // 옛주소 [$_TAG4_$]
        tags.add(tagIndex++, shippingAddress.getAddr1() + " " + WmpMaskingUtils.maskingAddressDetail(shippingAddress.getAddr2()));
        // 도로명 주소 [$_TAG5_$]
        tags.add(tagIndex++, getMailContentsCheck(shippingAddress.getRoadAddr1() + " " + WmpMaskingUtils.maskingAddressDetail(shippingAddress.getRoadAddr2())));
        // 배송 요청사항 [$_TAG6_$]
        tags.add(tagIndex++, getMailContentsCheck(shippingAddress.getFullMessage()));
        return tagIndex;
    }

    /**
     * 판매자 정보 셋팅
     */
    private void setPartnerInfo(PaymentOrder paymentOrder, List<String> tags, int tagIndex) {
        DealPartnerInfoDto dealPartnerInfoDto = getPartnerInfo(paymentOrder);
        if (dealPartnerInfoDto == null) {
            return;
        }

        // 판매자명 [$_TAG1_$]
        tags.add(tagIndex++, dealPartnerInfoDto.getBusinessNm());
        // 상호 [$_TAG2_$]
        tags.add(tagIndex++, dealPartnerInfoDto.getPartnerNm());
        // 대표자명 [$_TAG3_$]
        tags.add(tagIndex++, dealPartnerInfoDto.getPartnerOwner());
        // 전화번호 [$_TAG4_$]
        tags.add(tagIndex++, dealPartnerInfoDto.getInfoCenter());
        // 우편번호 [$_TAG5_$]
        tags.add(tagIndex++, dealPartnerInfoDto.getZipcode());
        // 지번주소 [$_TAG6_$]
        tags.add(tagIndex++, dealPartnerInfoDto.getAddr());
        // 도로명주소 [$_TAG7_$]
        tags.add(tagIndex, dealPartnerInfoDto.getRoadAddr());
    }

    /**
     * 상품 정보와 동일한 조건으로 하나의 판매자 정보만 조회함.
     */
    private DealPartnerInfoDto getPartnerInfo(PaymentOrder paymentOrder) {

        List<Bundle> bundleList = paymentOrder.getBundleList();
        if (CollectionUtils.isEmpty(bundleList)) {
            return null;
        }

        List<OrderProd> orderProdList = bundleList.get(0).getOrderProdList();
        if (CollectionUtils.isEmpty(orderProdList)) {
            return null;
        }

        String partnerId = orderProdList.get(0).getPartnerId();
        return partnerService.getDealPartnerInfo(partnerId);
    }

    /**
     * 메일에 들어갈 값이 없을경우 -으로 처리(ex. 배송요청사항)
     */
    private String getMailContentsCheck(String val) {
        return StringUtils.hasText(val) ? val : "-";
    }
}
