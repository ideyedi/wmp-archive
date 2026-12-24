package com.wemakeprice.order.adaptor.v1.ordersheet.product;

import com.wemakeprice.mart.adaptor.RemoteBranchType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class OrderSheetProductResponse {

    @ApiModelProperty(notes = "구매상품 상품유형 정보")
    private PurchaseProdType purchaseProdType;

    @ApiModelProperty(notes = "지점명")
    private String branchName;

    @ApiModelProperty(notes = "지점ID")
    private String branchId;

    @ApiModelProperty(notes = "지점타입")
    private RemoteBranchType branchType;

    @ApiModelProperty(notes = "지점그룹명")
    private String branchGroupName;

    private long cartNo;

    @ApiModelProperty(notes = "장바구니 상품 갯수", required = true)
    private int cartListLength;

    @ApiModelProperty(notes = "장바구니배송정책별리스트", required = true)
    private List<ProductBundle> productBundles;

    @ApiModelProperty(notes = "총 상품금액", required = true)
    private long totalPrice;

    @ApiModelProperty(notes = "배송비 총 금액", required = true)
    private long totalShipPrice;

    @ApiModelProperty(value = "제3자동의 리스트", required = true)
    private List<String> consentNoticeTypes;        // Type C가 포함 되어 있으면 conditionsStr => Y

    @ApiModelProperty(value = "제3자동의 문구 변경", required = true)
    private String conditionsStr;

    @ApiModelProperty(value = "약관목록", required = true)
    private List<ServiceTermsResponse> serviceTermsList;

    @ApiModelProperty(value = "개인정보 국외이전 글로벌 파트너 리스트", required = true)
    private List<GlobalPartnerResponse> globalPartnerList;

    @ApiModelProperty(value = "희망 배송일 선택 가능 날짜")
    private List<String> deliveryAvailableDateList;
}
