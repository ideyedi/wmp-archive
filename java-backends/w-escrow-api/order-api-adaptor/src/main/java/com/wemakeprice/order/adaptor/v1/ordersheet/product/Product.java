package com.wemakeprice.order.adaptor.v1.ordersheet.product;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class Product {

    private List<ProductOption> options;
    private boolean optionProd;     // 옵션상품여부
    private boolean txtOption;      // 텍스트옵션여부

    private long dealNo;
    private long prodNo;
    private long prodSalePrice;
    private long salePriceQty;
    private String prodType;        // 상품유형 (N:새상품, U:중고, R:리퍼, B:반품(리세일), O:주문제작, E:E티켓, L:지역상품, M:마트상품)
    private String bundleKind;      // 배송유형 (상품별 : PRD, 묶음배송 : BND)

    private String prodNm;
    private String imgUrl;
    private boolean adultLimit;
    private String partnerNm;
    private String partnerId;
    private String branchId;
    private List<MartPromotionKind> activePromotionKinds;

    private Integer lcateCd;    // 대
    private Integer mcateCd;    // 중
    private Integer scateCd;    // 소
    private Integer dcateCd;    // 세

    private String businessNm;
    private String displayBrandName;
    private String sellerProdCd; // 업체상품코드
    private String parcelCompanyCd;
    @Deprecated // todo - 모바일 주문서에서 product.hopeDeliveryType 제거 후 삭제 (미사용)
    private String hopeDeliveryType; // 희망배송일 사용 구분 ex) LG : L , 삼성 : S , 기타 :E

    public long getTotalSalePrice() {
        if (optionProd) {
            // 상품 optSalePrice에 gsfresh 지점가 적용이 안됨(당일배송은 옵션가 미적용)
            return options.stream().mapToLong(c -> c.getOptSalePrice() * c.getQty()).reduce(0L, Long::sum);
        }
        return this.prodSalePrice * this.salePriceQty;
    }
}
