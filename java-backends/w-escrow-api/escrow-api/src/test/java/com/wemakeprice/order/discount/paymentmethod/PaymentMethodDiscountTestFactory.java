package com.wemakeprice.order.discount.paymentmethod;

import com.wemakeprice.escrow.common.dto.benefit.ProdDiscountProvider;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DirectDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountCalculateType;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountOpt;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountProduct;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.util.CollectionUtils;

public class PaymentMethodDiscountTestFactory {

    public static final String[] PAYMENT_METHOD_TEST = {"TEST", "T001", "테스트"};
    public static final String[] PAYMENT_METHOD_SH = {"CARD", "W130", "신한카드"};
    public static final String[] PAYMENT_METHOD_LO = {"CARD", "W190", "롯데카드"};
    public static final String[] PAYMENT_METHOD_KM = {"CARD", "W010", "국민카드"};
    public static final String[] PAYMENT_METHOD_HN = {"CARD", "W050", "하나카드"};
    public static final String[] PAYMENT_METHOD_WPAY_SH = {"CARD", "W953", "위메프페이 신한카드"};
    public static final String[] PAYMENT_METHOD_WPAY_LO = {"CARD", "W952", "위메프페이 롯데카드"};
    public static final String[] PAYMENT_METHOD_WPAY_KM = {"CARD", "W956", "위메프페이 국민카드"};
    public static final String[] PAYMENT_METHOD_NPAY = {"EASY", "NPAY", "네이버페이"};

    private static final String COUPON_END_DT_FORMAT  = "yyyy-MM-dd HH:mm:ss";

    private static long issueNo = 0L;
    private static int couponNo = 0;
    private static long prodNo = 0L;
    private static int bundleKey = 0;

    public static long getIssueNo() {
        return ++issueNo;
    }

    public static int getCouponNo() {
        return ++couponNo;
    }

    public static long getProdNo() {
        return ++prodNo;
    }

    public static int getBundleKey() {
        return bundleKey++;
    }


    /*
     * DiscountBuilder
     */
    public static DiscountBuilder discountBuilder(DiscountType discountType) {
        return new DiscountBuilder(discountType);
    }

    public static class DiscountBuilder {

        private final DiscountType discountType;
        private DiscountProduct discountProduct;
        private long shipFee;
        private int discountPrice;
        private int discountRate;
        private int discountMax;
        private int purchaseMin;
        private ProdDiscountProvider provider;
        private long validDate;
        private String[] paymentMethod;
        private List<Long> prodNoList;
        private String wpayYn;

        private DiscountBuilder(DiscountType discountType) {
            this.discountType = discountType;
        }

        public DiscountBuilder discountProduct(DiscountProduct discountProduct) {
            this.discountProduct = discountProduct;
            return this;
        }

        public DiscountBuilder shipFee(long shipFee) {
            this.shipFee = shipFee;
            return this;
        }

        public DiscountBuilder discountPrice(int discountPrice) {
            this.discountPrice = discountPrice;
            return this;
        }

        public DiscountBuilder discountRate(int discountRate) {
            this.discountRate = discountRate;
            return this;
        }

        public DiscountBuilder discountMax(int discountMax) {
            this.discountMax = discountMax;
            return this;
        }

        public DiscountBuilder purchaseMin(int purchaseMin) {
            this.purchaseMin = purchaseMin;
            return this;
        }

        public DiscountBuilder provider(ProdDiscountProvider provider) {
            this.provider = provider;
            return this;
        }

        public DiscountBuilder validDate(long validDate) {
            this.validDate = validDate;
            return this;
        }

        public DiscountBuilder paymentMethod(String[] paymentMethod) {
            this.paymentMethod = paymentMethod;
            return this;
        }

        public DiscountBuilder prodNoList(List<Long> prodNoList) {
            this.prodNoList = prodNoList;
            return this;
        }

        public DiscountBuilder wpayYn(String wpayYn) {
            this.wpayYn = wpayYn;
            return this;
        }

        public DirectDiscount buildDirectDiscount() {
            DiscountCalculateType type = DiscountCalculateType.fromCode(this.discountType.name());
            List<DiscountOpt> discountOptList = this.discountProduct.getDiscountOptList();

            long salePriceDiscount;
            if (CollectionUtils.isEmpty(discountOptList)) {
                long discountAmt = type.calculate(this.discountProduct.getSalePrice(), this.discountPrice, this.discountRate, this.discountMax);
                salePriceDiscount = discountAmt * this.discountProduct.getSalePriceQty();

            } else {
                salePriceDiscount = discountOptList.stream()
                    .mapToLong(opt -> {
                        long discountAmt = type.calculate(opt.getOptSalePrice(), this.discountPrice, this.discountRate, this.discountMax);
                        if (opt.getOptSalePrice() > discountAmt) {
                            return discountAmt * opt.getOptQty();
                        }
                        return 0L;
                    }).sum();
            }

            DirectDiscount directDiscount = DirectDiscount.builder()
                .discountType(this.discountType)
                .discountPrice(this.discountPrice)
                .discountRate(this.discountRate)
                .discountMax(this.discountMax)
                .purchaseMin(this.purchaseMin)
                .parentMethodCd(this.paymentMethod == null ? "" : this.paymentMethod[0])
                .paymentMethod(this.paymentMethod == null ? "" : this.paymentMethod[1])
                .paymentMethodNm(this.paymentMethod == null ? "" : this.paymentMethod[2])
                .build();

            directDiscount.setProvider(this.provider == null ? null : provider.getCode());
            directDiscount.setSalePriceDiscount(salePriceDiscount);
            return directDiscount;
        }

        public CouponDiscount buildCouponDiscount() {

            DiscountCalculateType type = DiscountCalculateType.fromCode(this.discountType.name());

            long salePriceDiscount = 0L;
            if (this.discountProduct != null) {
                long totalSalePrice = this.discountProduct.getTotalSalePrice();
                long discountAmt = type.calculate(totalSalePrice, this.discountPrice, this.discountRate, this.discountMax);
                salePriceDiscount = discountAmt > totalSalePrice ? 0 : discountAmt;

            } else if (this.shipFee > 0L) {
                long discountAmt = type.calculate(this.shipFee, this.discountPrice, this.discountRate, this.discountMax);
                salePriceDiscount = discountAmt > this.shipFee ? 0 : discountAmt;
            }

            CouponDiscount couponDiscount = CouponDiscount.builder()
                .discountType(this.discountType)
                .discountPrice(this.discountPrice)
                .discountRate(this.discountRate)
                .discountMax(this.discountMax)
                .purchaseMin(this.purchaseMin)
                .parentMethodCd(this.paymentMethod == null ? "" : this.paymentMethod[0])
                .paymentMethod(this.paymentMethod == null ? "" : this.paymentMethod[1])
                .paymentMethodNm(this.paymentMethod == null ? "" : this.paymentMethod[2])
                .build();

            couponDiscount.setIssueNo(getIssueNo());
            couponDiscount.setCouponNo(getCouponNo());
            couponDiscount.setProdNoList(this.prodNoList);
            couponDiscount.setCouponEndDt(this.validDate == 0L ? null
                : LocalDateTime.of(LocalDate.now(), LocalTime.MAX)
                    .plusDays(this.validDate).format(DateTimeFormatter.ofPattern(COUPON_END_DT_FORMAT)));
            couponDiscount.setWpayYn(this.wpayYn);
            couponDiscount.setSalePriceDiscount(salePriceDiscount);

            return couponDiscount;
        }
    }
}
