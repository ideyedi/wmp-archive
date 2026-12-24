package com.wemakeprice.escrow.common.dto.order.complete;

import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.escrow.common.dto.order.OrderBannerManage;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.order.production.PurchaseMart;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.io.Serializable;
import java.util.List;

/**
 * Created by we on 2017- 2- 14.
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ApiModel("주문완료")
public class OrderCompleteResponse extends BaseModel implements Serializable {

    @ApiModelProperty(value = "주문완료-배송정보", required = true, position = 1)
    private OrderCompleteShipInfo orderCompleteShipInfo;

    @ApiModelProperty(value = "주문완료-결제정보", required = true, position = 2)
    private OrderCompletePaymentInfo orderCompletePaymentInfo;

    @ApiModelProperty(value = "주문완료-구매정보", required = true, position = 3)
    private Purchase purchase;

    @ApiModelProperty(value = "주문대상 상품리스트", required = true, position = 4)
    private List<OrderCompleteProd> orderProdList;

    @ApiModelProperty(value = "주문대상 번들리스트", required = true, position = 5)
    private List<Bundle> bundleList;

    @ApiModelProperty(value = "배너 정보", required = true, position = 6)
    private OrderBannerManage orderBannerManage;

    private boolean isMemberOrderTrue;

    private String productUrl;

    private String liveProductUrl;

    @ApiModelProperty(notes = "플랫폼", required = true)
    private String platForm;

    @ApiModelProperty(notes = "osType")
    private String osType;

    @ApiModelProperty(notes = "구매번호")
    private long purchaseNo;

    @ApiModelProperty(notes = "배송정보 노출여부 (true:노출, false:미노출)")
    private boolean displayShipAddr;

    @Nullable
    @ApiModelProperty(notes = "마트정보")
    private PurchaseMart purchaseMart;

    @ApiModelProperty(value = "선물하기 정보")
    private OrderCompleteGiftInfo orderCompleteGiftInfo;
}
