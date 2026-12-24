package com.wemakeprice.escrow.common.dto.order.production;

import com.wemakeprice.escrow.common.dto.cart.Cart.CartType;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import com.wemakeprice.mart.adaptor.RemoteBranchType;
import com.wemakeprice.order.OrderableItem;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

import static com.wemakeprice.escrow.common.Constants.N;

/**
 * Created by escrow on 2017. 4. 21..
 */
@Data
public class OrderProd implements Cloneable, OrderableItem {

    @ApiModelProperty(notes = "주문 번호", required = true)
    private long orderNo;
    @ApiModelProperty(notes = "구매 번호", required = true)
    private long purchaseNo;
    @ApiModelProperty(notes = "묶음 번호", required = true)
    private long bundleNo;
    @ApiModelProperty(notes = "딜 번호")
    private long dealNo;
    @ApiModelProperty(notes = "상품 번호", required = true)
    private long prodNo;
    @ApiModelProperty(notes = "상품명", required = true)
    private String prodNm;
    @ApiModelProperty(notes = "상품 수량", required = true)
    private int prodQty;
    @ApiModelProperty(notes = "최소구매수량", required = true)
    private int purchaseMinCount;
    @ApiModelProperty(notes = "정상 가격", required = true)
    private Long originPrice;
    @ApiModelProperty(notes = "상품 가격", required = true)
    private long prodPrice;
    @ApiModelProperty(notes = "주문 가격", required = true)
    private long orderPrice;
    @ApiModelProperty(notes = "할인 가격", required = true)
    private long discountPrice;
    @ApiModelProperty
    private String partnerGroupId;
    @ApiModelProperty(notes = "파트너아이디", required = true)
    private String partnerId;
    @ApiModelProperty(notes = "거래 유형", required = true)
    private String tradeType;
    @ApiModelProperty(notes = "세금여부", required = true)
    private String taxYn;
    @ApiModelProperty(notes = "판매자상품코드", required = true)
    private String sellerProdCd;
    @ApiModelProperty(notes = "MD 사원번호", required = true)
    private String mdEmpNo;
    @ApiModelProperty(notes = "플랫폼", required = true)
    private UserAgentType platform;
    @ApiModelProperty(notes = "모바일기기OS (ANDROID, IOS,WINDOWS,MAC_OS,MAX_OS_X,UNKNOWN)", required = true)
    private UserDeviceOsType osType;
    @ApiModelProperty(notes = "제휴코드", required = true)
    private Long affiliateCd;
    @ApiModelProperty(notes = "제휴매출코드", required = true)
    private String affiliateExtraNo;
    @ApiModelProperty(notes = "수수로율", required = true)
    private BigDecimal commissionRate;
    @ApiModelProperty(notes = "수수로액", required = true)
    private Integer commissionPrice;
    @ApiModelProperty(notes = "수수료 부과 기준 (정률:FR, 정액:FA)", required = true)
    private String commissionType;
    @ApiModelProperty(notes = "정산금액(개당)", required = true)
    private Long costPrice;
    @ApiModelProperty(notes = "옵션상품 여부")
    private String optSelUseYn;
    @ApiModelProperty(notes = "텍스트 상품 여부")
    private String optTxtUseYn;
    @ApiModelProperty(notes = "등록일시")
    private String regDt;
    @ApiModelProperty(notes = "변경일시")
    private String chgDt;
    @ApiModelProperty(notes = "옵션")
    private List<OrderOpt> orderOpt;
    @ApiModelProperty(notes = "할인정보")
    private OrderDiscount orderDiscount;
    @ApiModelProperty(value = "대카테고리")
    private Integer lcateCd;
    @ApiModelProperty(value = "중카테고리")
    private Integer mcateCd;
    @ApiModelProperty(value = "소카테고리")
    private Integer scateCd;
    @ApiModelProperty(value = "세카테고리")
    private Integer dcateCd;
    @ApiModelProperty(value = "가격비교 등록여부 (Y:등록, N:미등록)")
    private String epYn;
    @ApiModelProperty(notes = "파트너 수수료 적용여부")
    private String epCommissionYn;
    @ApiModelProperty(value = "위메프 할인 지원 여부(Y:지원, N:지원안함)")
    private String epDiscountSupportYn;
    @ApiModelProperty(value = "13자리/10자리 ISBN 코드")
    private String isbn13;
    @ApiModelProperty(value = "상품유형 (N:새상품, U:중고, R:리퍼, B:반품(리세일), O:주문제작, E:E티켓, M:마트)")
    private String prodType;
    @ApiModelProperty(value = "판매유형")
    private String mallType;
    @ApiModelProperty(value = "e-Ticket 발급연동 채널")
    private String issueChannel;
    @ApiModelProperty(value = "카트구분")
    private CartType cartType;
    @ApiModelProperty(value = "마트구분")
    private String martType;
    @ApiModelProperty(value = "지점번호")
    private String branchId;
    @ApiModelProperty(value = "지점사용여부")
    private String branchUesYn;
    @ApiModelProperty(value = "지점이름")
    private String branchNm;
    @ApiModelProperty(value = "지점유형")
    private RemoteBranchType branchType;
    @ApiModelProperty(value = "wmp_pcstamp")
    private String pcstamp;
    private Long linkPriceOrderPrice; // 링크프라이스 주문가격

    public String getEpCommissionYn() {
        return EscrowStringUtils.NVL(epCommissionYn, N);
    }

    /* OrderProd Clone */
    public OrderProd clone() throws CloneNotSupportedException {
        return (OrderProd) super.clone();
    }

    @Override
    public long getProductNo() {
        return prodNo;
    }

    @Override
    public int getQuantity() {
        return prodQty;
    }

    @Override
    public long getSalePrice() {
        return prodPrice;
    }

    public long getOrderPrice() {
        return orderOpt.stream()
                .mapToLong(opt -> (prodPrice + opt.getOptPrice()) * opt.getOptQty())
                .reduce(0L, Long::sum);
    }

    public long getDiscountedOrderPrice() {
        return this.getOrderPrice() - discountPrice;
    }
}
