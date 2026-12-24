package com.wemakeprice.escrow.common.dto.ship;

import com.wemakeprice.escrow.common.Constants;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.util.StringUtils;

/**
 * Created by hoons on 2017. 6. 27..
 */
@Data
public class ShippingAddress {
    @ApiModelProperty(notes = "배송주소번호", required = true)
    private long shipAddrNo;
    @ApiModelProperty(notes = "받는사람성명", required = true)
    private String receiverName;
    @ApiModelProperty(notes = "별칭")
    private String alias;
    @ApiModelProperty(notes = "우편번호", required = true)
    private String zipcode;
    @ApiModelProperty(notes = "기본주소", required = true)
    private String addr1;
    @ApiModelProperty(notes = "상세주소", required = true)
    private String addr2;
    @ApiModelProperty(notes = "도로명기본주소", required = true)
    private String roadAddr1;
    @ApiModelProperty(notes = "도로명상세주소", required = true)
    private String roadAddr2;
    @ApiModelProperty(notes = "전화번호", required = true)
    private String phone;
    @ApiModelProperty(notes = "배송메세지코드", required = true)
    private String messageCd;
    @ApiModelProperty(notes = "메송메세지", required = true)
    private String message;
    @ApiModelProperty(notes = "안심번호사용여부(Y:사용,N:미사용)", required = true)
    private String safetyNoUseYn;
    @ApiModelProperty(notes = "등록일시", required = true)
    private String regDt;
    @ApiModelProperty(notes = "수정자ID", required = true)
    private String chgId;
    @ApiModelProperty(notes = "수정일시", required = true)
    private String chgDt;
    @ApiModelProperty(notes = "기본주소여부", required = true)
    private String baseAddrRegYn;
    @ApiModelProperty(value = "배송지 배송지역유형")
    private String shipAreaType;
    @ApiModelProperty(notes = "출입방법코드 (PW: 공동현관비밀번호, SO: 경비실호출, FREE: 자유출입가능", required = true)
    private String doorAccess;
    @ApiModelProperty(notes = "출입방법추가정보", required = true)
    private String doorAccessExtra;
    @ApiModelProperty(notes = "지점 유형 (S:당일배송 , C:전국택배, D:새벽배송)", required = true)
    private String branchType;
    @ApiModelProperty(notes = "희망 배송일 (yyyy년 mm월 dd일)")
    private String hopeDeliveryDate;

    public String getFullMessage() {
        // 희망 배송일 미입력 시
        if (StringUtils.isEmpty(this.hopeDeliveryDate)) {
            return this.message;
        }

        // 희망 배송일 + 배송 요청 메시지
        StringBuilder strBuilder = new StringBuilder("[희망배송일] ");
        strBuilder.append(this.hopeDeliveryDate);
        if (StringUtils.hasText(this.message)) {
            strBuilder.append(" ").append(this.message);
        }
        return strBuilder.toString();
    }
}
