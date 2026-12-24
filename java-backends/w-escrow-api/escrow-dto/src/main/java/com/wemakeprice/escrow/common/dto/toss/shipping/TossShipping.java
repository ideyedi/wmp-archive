package com.wemakeprice.escrow.common.dto.toss.shipping;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class TossShipping {

    @Schema(description = "받는 사람", required = true)
    private String receiverName;

    @Schema(description = "우편번호", required = true)
    private String zipCode;

    @Schema(description = "기본주소", required = true)
    private String address;

    @Schema(description = "상세주소", required = true)
    private String detailAddress;

    @Schema(description = "핸드폰번호", required = true)
    private String receiverPhone;

    @Schema(description = "배송시 요청사항")
    private String memo;
}
