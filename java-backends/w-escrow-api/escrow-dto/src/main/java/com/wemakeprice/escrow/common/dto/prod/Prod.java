package com.wemakeprice.escrow.common.dto.prod;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.collect.Lists;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.order.product.ProductType;
import com.wemakeprice.order.product.SaleStatus;
import com.wemakeprice.order.product.TransType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;
import java.util.List;

import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_M;

@Data
@Alias("Order.Prod")
@ApiModel("Order > 상품정보")
public class Prod implements Serializable {
    private static final long serialVersionUID = -7674163614123124381L;

    @ApiModelProperty(value = "기본정보", required = true, position = 1)
    private Basic basic;

    @ApiModelProperty(value = "판매정보", required = true, position = 2)
    private Sale sale;

    @ApiModelProperty(value = "배송정보", required = true, position = 3)
    private Ship ship;

    @ApiModelProperty(value = "파트너몰정보", required = true)
    private Partner partner;

    @ApiModelProperty(value = "기타정보", required = true, position = 4)
    private Etc etc;

    @ApiModelProperty(value = "티켓정보", required = true, position = 4)
    private Ticket ticket;

    @ApiModelProperty(value = "옵션정보", required = true, position = 5)
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Option option;

    @ApiModelProperty(value = "메인이미지정보", required = true, position = 6)
    private List<MainImg> mainImgList;

    @ApiModelProperty(value = "상품추가정보", required = true, position = 7)
    private Addition addition = new Addition();

    @ApiModelProperty(value = "마트정보", required = true)
    private MartProdBranch martProdBranch;

    public long getSalePrice() {
        if (getMartProdBranch() != null && StringUtils.isNotEmpty(getMartProdBranch().getBranchId())) {
            return getMartProdBranch().getBranchSalePrice();
        }
        return getSale().getSalePrice();
    }

    public long getProdNo() {
        return basic.getProdNo();
    }

    public long getProductNo() {
        return getBasic().getProdNo();
    }

    public ProductType getProductType() {
        return ProductType.from(basic.getProdType());
    }

    public SaleStatus getSaleStatus() {
        return SaleStatus.from(basic.getSaleStatus());
    }

    public TransType getTransType() {
        return TransType.from(basic.getTransType());
    }

    /**
     * 장바구니 제한 여부
     *
     * @return true 제한
     */
    public boolean isBasketLimit() {
        return Constants.isTrue(sale.getBasketLimitYn());
    }

    // Y가 아닐경우 비노출 처리
    public boolean isDisplay() {
        return Constants.Y.equals(basic.getDispYn());
    }

    // WStyle 인 경우 Y 와 D 가 아니면 비노출
    public boolean isWStyleDisplay() {
        return Constants.Y.equals(basic.getDispYn()) || Constants.D.equals(basic.getDispYn());
    }

    public boolean isLocalLiquor() {
        if (etc == null) {
            return false;
        }
        return Constants.isTrue(etc.getLocalLiquorYn());
    }

    public boolean useOption() {
        return Constants.isTrue(getOption().getSel().getOptUseYn());
    }

    public String getPartnerId() {
        return getBasic().getPartnerId();
    }

    public boolean isStockCheck() {
        return !ORDER_PROD_PROD_TYPE_M.equals(getBasic().getProdType());
    }

    public String getShipMethod() {
        // 특정상품 배송방법 설정
        ProductType productType = getProductType();
        if (ProductType.E_TICKET == productType) {
            return ShipMethod.E_TICKET.getCode();
        }
        if (ProductType.LOCAL == productType) {
            return ShipMethod.LOCAL_TICKET.getCode();
        }
        return getShip().getShipMethod();
    }

    @JsonIgnore
    public List<String> getCategoryIds() {
        List<String> result = Lists.newArrayList();
        if (getBasic().getLcateCd() != null) {
            result.add(String.valueOf(getBasic().getLcateCd()));
        }
        if (getBasic().getMcateCd() != null) {
            result.add(String.valueOf(getBasic().getMcateCd()));
        }
        if (getBasic().getScateCd() != null) {
            result.add(String.valueOf(getBasic().getScateCd()));
        }
        if (getBasic().getDcateCd() != null) {
            result.add(String.valueOf(getBasic().getDcateCd()));
        }
        return result;
    }

    public boolean isMartProduct() {
        return ProductType.MART == getProductType();
    }
}
