package com.wemakeprice.escrow.common.dto.prod;

import com.wemakeprice.escrow.common.Constants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.ibatis.type.Alias;

@Data
@Alias("Order.Etc")
@ApiModel("Order > 기타정보")
public class Etc {
    @ApiModelProperty(value = "19금 제한여부 (Y:제한사용, N:제한미사용)", required = true, position = 1)
    private String adultLimitYn;
    @ApiModelProperty(value = "전통주 여부 (Y:전통주, N:전통주아님)", required = true, position = 2)
    private String localLiquorYn;
    @ApiModelProperty(value = "MD 사번", required = true, position = 3)
    private String mdEmpNo;
    @ApiModelProperty(value = "업체상품코드", required = false, position = 4)
    private String sellerProdCd;
    @ApiModelProperty(value = "가격비교 등록여부 (Y:등록, N:미등록)", required = true, position = 5)
    private String epYn;
    @ApiModelProperty(value = "업체별 제휴 수수료 부담여부 (Y:부담, N:부담안함)", required = true, position = 6)
    private String epDiscountSupportYn;
    @ApiModelProperty(value = "위메프지원 할인프로그램 신청여부 (Y:신청, N:신청안함) - 파트너사 동의여부", required = true, position = 7)
    private String wmpSupportDiscountYn;
    @ApiModelProperty(value = "상품 즉시할인 수수료 지원여부(Y:지원, N:지원안함)", required = true, position = 8)
    private String prodDiscountSupportYn;
    @ApiModelProperty(value = "제휴 즉시할인 수수료 지원여부 (Y:지원, N:지원안함)", required = true, position = 9)
    private String affiDiscountSupportYn;
    @ApiModelProperty(value = "상품 쿠폰 수수료 지원여부 (Y:지원, N:지원안함)", required = true, position = 10)
    private String couponDiscountSupportYn;

    public boolean isProductDiscountSupport() {
        return Constants.isTrue(getProdDiscountSupportYn());
    }

    public boolean isAffiDiscountSupport() {
        return Constants.isTrue(getAffiDiscountSupportYn());
    }
}
