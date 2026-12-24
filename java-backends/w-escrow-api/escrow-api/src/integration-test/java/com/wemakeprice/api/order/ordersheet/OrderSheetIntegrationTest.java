package com.wemakeprice.api.order.ordersheet;

import com.wemakeprice.api.order.AbstractIntegrationTest;
import com.wemakeprice.api.order.helper.ordersheet.OrderSheetRequest;
import com.wemakeprice.api.order.helper.ordersheet.TestOrderSheetHelper;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import com.wemakeprice.escrow.common.dto.cart.CartResponse;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;


public class OrderSheetIntegrationTest extends AbstractIntegrationTest {
    @Autowired
    private TestOrderSheetHelper orderSheetHelper;

    @Test
    public void testGetOrderSheet() throws Exception {

        OrderSheetRequest request = OrderSheetRequest.builder().build();

        CartResponse orderSheet = this.orderSheetHelper.directOrder(request);

        assertThat(orderSheet.getUser().getUserName()).isEqualTo("정명원");
        assertThat(orderSheet.getTotalPrice()).isNotZero();

        assertThat(orderSheet.getCartShipPolicyNoList().size()).isEqualTo(1);

        CartShipPolicyNo deliveryPolicy = orderSheet.getCartShipPolicyNoList().get(0);
        assertThat(deliveryPolicy.getShipPolicyNo()).isEqualTo("1231");
        assertThat(deliveryPolicy.getShipSalePrice()).isEqualTo(9900);
        assertThat(deliveryPolicy.getFreeCondition()).isEqualTo(20000);

        assertThat(deliveryPolicy.getCartList().size()).isEqualTo(1);
        assertThat(deliveryPolicy.getShipProdNo()).isEqualTo("100078375");
        assertThat(deliveryPolicy.isProdFreeCondition()).isEqualTo(false);
        assertThat(deliveryPolicy.getPrepaymentYn()).isEqualTo("Y");
        assertThat(deliveryPolicy.getAddShipPriceYn()).isEqualTo("N");
        assertThat(deliveryPolicy.getJejuShipPrice()).isZero();

        assertThat(orderSheet.isPersonalOverseaFlag()).isFalse();

        assertThat(orderSheet.getDirectList().size()).isEqualTo(1);
        DiscountOrderGetDto directDiscount = orderSheet.getDirectList().get(0);
        assertThat(directDiscount.getDiscountNo()).isEqualTo(3940);
        assertThat(directDiscount.getDiscountNm()).isEqualTo("[주문] 즉시할인");
        assertThat(directDiscount.getDiscountKind()).isEqualTo("PROD");
        assertThat(directDiscount.getDiscountType()).isEqualTo("PRICE");
        assertThat(directDiscount.getDiscountPrice()).isEqualTo(500);
        assertThat(directDiscount.getDiscountRate()).isEqualTo(0);
        assertThat(directDiscount.getDiscountMax()).isEqualTo(0);
        assertThat(directDiscount.getPurchaseMin()).isEqualTo(0);
        assertThat(directDiscount.getIssueStartDt()).isEqualTo("2020-02-24 16:03:00");
        assertThat(directDiscount.getIssueEndDt()).isEqualTo("2020-12-31 16:00:59");
        assertThat(directDiscount.getApplyScope()).isEqualTo("PROD");
        assertThat(directDiscount.getApplyCd()).isEqualTo("100078375");
        assertThat(directDiscount.getPaymentMethod()).isEmpty();
        assertThat(directDiscount.getPaymentMethodNm()).isNull();
        assertThat(directDiscount.getShareWmp()).isEqualTo(100);
        assertThat(directDiscount.getShareSeller()).isEqualTo(0);
        assertThat(directDiscount.getShareCard()).isEqualTo(0);
        assertThat(directDiscount.getChannelId()).isEqualTo(0);
        assertThat(directDiscount.getProvider()).isEqualTo("ADMIN");
        assertThat(directDiscount.getDiscount()).isEqualTo(500);
        assertThat(directDiscount.getIsSupportWmp()).isEqualTo("Y");
        assertThat(directDiscount.getIsSupportWmpExcept()).isEqualTo("N");
        assertThat(directDiscount.getSalePriceDiscount()).isEqualTo(500);
        assertThat(directDiscount.getProdNo()).isEqualTo(100078375);

        assertThat(orderSheet.getUser().getMid()).isEqualTo(request.getMid());
        assertThat(orderSheet.getUser().getUserStatus()).isEqualTo(1);

        // 포인트 노출여부
        assertThat(orderSheet.getIsPoint()).isEqualTo("1");
        // 할부 여부
        assertThat(orderSheet.getIsInstallment()).isEqualTo("1");
        // 무이자 지원여부
        assertThat(orderSheet.getIsFreeInterest()).isEqualTo("1");

        // 최근 결제수단
        assertThat(orderSheet.getRecentlyMemberMethod().getMid()).isEqualTo(request.getMid());
        assertThat(orderSheet.getRecentlyMemberMethod().getParentMethodCd()).isEqualTo(ParentMethodCd.VBANK);
        assertThat(orderSheet.getRecentlyMemberMethod().getMethodCd()).isEqualTo("W011");

        // 환불코드
        assertThat(orderSheet.getRefundCodeList().size()).isEqualTo(24);
        assertThat(orderSheet.getRefundCodeList().get(0).getMcNm()).isEqualTo("기업은행");

        assertThat(orderSheet.getTotalPrice()).isEqualTo(9900);
        assertThat(orderSheet.getTotalShipPrice()).isEqualTo(1000);
        assertThat(orderSheet.isCartDiscount()).isTrue();
        assertThat(orderSheet.getTotalSalePriceDiscount()).isEqualTo(500);
        assertThat(orderSheet.getAdultLimitYn()).isEqualTo("N");

        assertThat(orderSheet.getCartListLength()).isEqualTo(1);
        assertThat(orderSheet.getPlatForm()).isEqualTo(request.getUserAgentType().name());
        assertThat(orderSheet.getLocalLiquorYn()).isEqualTo("N");
        assertThat(orderSheet.getExistsIos()).isEqualTo("N");
        assertThat(orderSheet.isDisplaySafetyNumber()).isTrue();
        assertThat(orderSheet.isExistsNpuRpuProd()).isFalse();

        assertThat(orderSheet.getUserPoint().getMid()).isEqualTo(Long.toString(request.getMid()));
        assertThat(orderSheet.getUserPoint().getTotalPoint()).isNotEmpty();
        assertThat(orderSheet.getMemberCashReceipt().getMid()).isEqualTo(request.getMid());
        assertThat(orderSheet.getMemberCashReceipt().getCashReceiptUsage()).isEqualTo("RP");

    }
}
