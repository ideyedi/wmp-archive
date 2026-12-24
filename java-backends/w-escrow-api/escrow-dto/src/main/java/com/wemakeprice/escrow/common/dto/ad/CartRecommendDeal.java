package com.wemakeprice.escrow.common.dto.ad;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.escrow.common.dto.deal.Category;
import com.wemakeprice.escrow.common.dto.deal.DealLink;
import com.wemakeprice.escrow.common.dto.deal.DetailCobuy;
import com.wemakeprice.escrow.common.dto.deal.Label;
import com.wemakeprice.escrow.common.dto.deal.ReviewOutline;
import com.wemakeprice.escrow.common.dto.deal.ShipGuide;
import com.wemakeprice.escrow.common.dto.deal.Sticker;
import com.wemakeprice.escrow.common.dto.deal.Store;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Setter
@Getter
public class CartRecommendDeal {

    private int idx;
    private AdvertisementAttr ad;
    private String traceCode; // event tracking code
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private DealLink link; // 링크 스펙
    private String dispNm; // 상품명 / 딜 제목
    private String largeImgUrl; // 상품 이미지 (368 * 368)
    private String mediumImgUrl; // 상품 이미지 (266 * 266)
    private String smallImgUrl; // 상품 이미지 (160 * 160)
    private String wideImgUrl; // APP 리스팅 이미지 (580 * 320)
    private String originImgUrl; // 원본 이미지 (460 * 460)
    private long originPrice; // 정상 가격
    private String refPriceType; // 기준가격 유형 (WMP: 위메프가, LIM: 한정판, CHN: 찬스딜, BLK: 블랙딜)
    private String refPriceText; // 기준가격 유형 텍스트
    private String refPriceTextColor; // 기준가격 유형 텍스트 색상
    private long salePrice; // 판매가
    private String salePriceSuffix; // 가격 단위 텍스트
    private Long discountPrice; // 즉시할인 적용가격
    private String discountType; // 할인 가격 유형
    private String discountText; // 즉시할인 문구
    private String discountTextColor; // 즉시할인 문구 색상
    private long discountRate; // 할인율
    private String discountRateColor; // 할인율 색상
    private String adultLimitYn; // 성인인증(19금) 여부
    private long salesCount; // 판매수량
    private List<Label> pcLabelList; // PC 수동라벨 정보
    private List<Label> labelList; // 수동라벨 정보
    private String shipText; // 배송유형 텍스트
    private long freeCondition; // 무료배송 조건
    private String autoLabel1; // 자동 라벨
    private String autoLabel2; // 자동 라벨
    private double reviewAvgPoint; // 구매후기 평균 별점
    private String mallType; // 몰타입 (BIZ: 비즈몰, HDN: 히든프라이스, NOR: 일반)
    private DetailCobuy cobuy; // 모객정보
    private Sticker sticker; // 스티커
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Tracker tracker; // 광고 로그나 클릭 URL 정보
    private Long reviewCount; // 구매후기 수량
    private ShipGuide shipGuide; // 발송정보
    private Category categoryInfo; // 카테고리
    private PriceComparison priceComparison; // 타사 가격 비교 정보
    private long saleEndTime; // 판매 종료일
    private Store store; // 위픽 하단 개인화 광고 노출 시 스토어 정보
    private ReviewOutline reviewOutline; // 한줄 리뷰
    @JsonProperty("shipGuide_v1")
    private ShipGuide shipGuideV1; // 발송정보 v1
}
