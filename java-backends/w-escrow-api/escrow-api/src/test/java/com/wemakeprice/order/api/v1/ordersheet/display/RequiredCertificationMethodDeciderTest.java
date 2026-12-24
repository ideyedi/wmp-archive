package com.wemakeprice.order.api.v1.ordersheet.display;

import com.wemakeprice.order.adaptor.v1.ordersheet.display.OrderSheetDisplayControlRequest;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.CertificationMethod;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class RequiredCertificationMethodDeciderTest {

    /**
     * 비회원 : 본인인증
     */
    @Test
    public void nonMember() {
        OrderSheetDisplayControlRequest request = new OrderSheetDisplayControlRequest();
        request.setMid(0L);

        assertThat(RequiredCertificationMethodDecider.requiredCertificationMethod(request)).isEqualTo(CertificationMethod.IDENTITY_CERT);
    }

    /**
     * 사업자회원 : 인증 필요 없음
     */
    @Test
    public void businessMember() {
        OrderSheetDisplayControlRequest request = new OrderSheetDisplayControlRequest();
        request.setMid(2004L);
        request.setBusinessMember(true);

        assertThat(RequiredCertificationMethodDecider.requiredCertificationMethod(request)).isEqualTo(CertificationMethod.NONE);
    }

    /**
     * 사업자회원-성인 상품 : 본인인증
     */
    @Test
    public void businessMember_adultProduct() {
        OrderSheetDisplayControlRequest request = new OrderSheetDisplayControlRequest();
        request.setMid(2004L);
        request.setBusinessMember(true);
        request.setMobile1("010");
        request.setCertificate(false);
        request.setAdultLimit(true);

        assertThat(RequiredCertificationMethodDecider.requiredCertificationMethod(request)).isEqualTo(CertificationMethod.IDENTITY_CERT);
    }

    /**
     * 등록 된 휴대폰 번호가 없는 회원 : 본인인증
     */
    @Test
    public void memberWithoutPhoneNumber() {
        OrderSheetDisplayControlRequest request = new OrderSheetDisplayControlRequest();
        request.setMid(2004L);
        request.setBusinessMember(false);

        assertThat(RequiredCertificationMethodDecider.requiredCertificationMethod(request)).isEqualTo(CertificationMethod.IDENTITY_CERT);
    }

    /**
     * 인증 된 회원 : 인증 필요 없음
     */
    @Test
    public void certifiedMember() {
        OrderSheetDisplayControlRequest request = new OrderSheetDisplayControlRequest();
        request.setMid(2004L);
        request.setBusinessMember(false);
        request.setMobile1("010");
        request.setCertificate(true);

        assertThat(RequiredCertificationMethodDecider.requiredCertificationMethod(request)).isEqualTo(CertificationMethod.NONE);
    }

    /**
     * 등록 된 휴대폰이 있는 비인증 회원 : SMS인증
     */
    @Test
    public void uncertifiedMember() {
        OrderSheetDisplayControlRequest request = new OrderSheetDisplayControlRequest();
        request.setMid(2004L);
        request.setBusinessMember(false);
        request.setMobile1("010");
        request.setCertificate(false);
        request.setSmsCert(false);

        assertThat(RequiredCertificationMethodDecider.requiredCertificationMethod(request)).isEqualTo(CertificationMethod.SMS_CERT);
    }

    /**
     * 인증 된 회원인데 핸드폰 초기화 된 회원 : 본인인증
     */
    @Test
    public void certifiedMember_noMobile() {
        OrderSheetDisplayControlRequest request = new OrderSheetDisplayControlRequest();
        request.setMid(2004L);
        request.setBusinessMember(false);
        request.setCertificate(true);

        assertThat(RequiredCertificationMethodDecider.requiredCertificationMethod(request)).isEqualTo(CertificationMethod.IDENTITY_CERT);
    }

    /**
     * 등록 된 휴대폰이 없는 비인증 회원 : 본인인증
     */
    @Test
    public void uncertifiedMemberWithoutMobile() {
        OrderSheetDisplayControlRequest request = new OrderSheetDisplayControlRequest();
        request.setMid(2004L);
        request.setBusinessMember(false);
        request.setMobile1("02");
        request.setCertificate(false);
        request.setSmsCert(false);

        assertThat(RequiredCertificationMethodDecider.requiredCertificationMethod(request)).isEqualTo(CertificationMethod.IDENTITY_CERT);
    }

    /**
     * 인증 성인 회원-성인상품 : 인증 불필요
     */
    @Test
    public void certifiedMember_adultProduct() {
        OrderSheetDisplayControlRequest request = new OrderSheetDisplayControlRequest();
        request.setMid(2004L);
        request.setBusinessMember(false);
        request.setMobile1("010");
        request.setCertificate(true);
        request.setAdult(true);
        request.setAdultLimit(true);

        assertThat(RequiredCertificationMethodDecider.requiredCertificationMethod(request)).isEqualTo(CertificationMethod.NONE);
    }

    /**
     * 인증 미성인 회원-성인상품 : 본인인증
     */
    @Test
    public void notAdultMember_adultProduct() {
        OrderSheetDisplayControlRequest request = new OrderSheetDisplayControlRequest();
        request.setMid(2004L);
        request.setBusinessMember(false);
        request.setMobile1("010");
        request.setCertificate(true);
        request.setAdult(false);
        request.setAdultLimit(true);

        assertThat(RequiredCertificationMethodDecider.requiredCertificationMethod(request)).isEqualTo(CertificationMethod.IDENTITY_CERT);
    }

    /**
     * 미인증-성인상품 : 본인인증
     */
    @Test
    public void uncertifiedMember_adultProduct() {
        OrderSheetDisplayControlRequest request = new OrderSheetDisplayControlRequest();
        request.setMid(2004L);
        request.setBusinessMember(false);
        request.setMobile1("010");
        request.setCertificate(false);
        request.setAdult(false);
        request.setAdultLimit(true);

        assertThat(RequiredCertificationMethodDecider.requiredCertificationMethod(request)).isEqualTo(CertificationMethod.IDENTITY_CERT);
    }

    /**
     * 인증 회원-NPU상품 : 인증 불필요
     */
    @Test
    public void certifiedMember_npuProduct() {
        OrderSheetDisplayControlRequest request = new OrderSheetDisplayControlRequest();
        request.setMid(2004L);
        request.setBusinessMember(false);
        request.setMobile1("010");
        request.setCertificate(true);
        request.setContainNpu(true);

        assertThat(RequiredCertificationMethodDecider.requiredCertificationMethod(request)).isEqualTo(CertificationMethod.NONE);
    }

    /**
     * 미인증 회원-NPU상품 : 본인인증
     */
    @Test
    public void uncertifiedMember_npuProduct() {
        OrderSheetDisplayControlRequest request = new OrderSheetDisplayControlRequest();
        request.setMid(2004L);
        request.setBusinessMember(false);
        request.setMobile1("010");
        request.setCertificate(false);
        request.setContainNpu(true);

        assertThat(RequiredCertificationMethodDecider.requiredCertificationMethod(request)).isEqualTo(CertificationMethod.IDENTITY_CERT);
    }

    /**
     * 인증 회원-본인인증상품 : 캡챠인증
     */
    @Test
    public void certifiedMember_icpProduct() {
        OrderSheetDisplayControlRequest request = new OrderSheetDisplayControlRequest();
        request.setMid(2004L);
        request.setBusinessMember(false);
        request.setMobile1("010");
        request.setCertificate(true);
        request.setContainIcp(true);

        assertThat(RequiredCertificationMethodDecider.requiredCertificationMethod(request)).isEqualTo(CertificationMethod.CAPTCHA_CERT);
    }

    /**
     * 인증 회원-휴대폰 없음-본인인증상품 : 본인인증
     */
    @Test
    public void certifiedMember_noPhone_icpProduct() {
        OrderSheetDisplayControlRequest request = new OrderSheetDisplayControlRequest();
        request.setMid(2004L);
        request.setBusinessMember(false);
        request.setCertificate(true);
        request.setContainIcp(true);

        assertThat(RequiredCertificationMethodDecider.requiredCertificationMethod(request)).isEqualTo(CertificationMethod.IDENTITY_CERT);
    }

    /**
     * 미인증 회원-본인인증상품 : 본인인증
     */
    @Test
    public void uncertifiedMember_icpProduct() {
        OrderSheetDisplayControlRequest request = new OrderSheetDisplayControlRequest();
        request.setMid(2004L);
        request.setBusinessMember(false);
        request.setMobile1("010");
        request.setCertificate(false);
        request.setContainIcp(true);

        assertThat(RequiredCertificationMethodDecider.requiredCertificationMethod(request)).isEqualTo(CertificationMethod.IDENTITY_CERT);

    }
}