package com.wemakeprice.order.adaptor.v1.ordersheet.payment;

import com.wemakeprice.order.adaptor.v1.ordersheet.user.UserClassifyType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class FindPaymentsRequest {

    @Schema(description = "회원번호", required = true)
    private long mid;

    @Schema(description = "사용자 분류 유형", required = true)
    private UserClassifyType userClassifyType;

    @Schema(description = "상품번호 목록", required = true)
    private List<Long> prodNoList;

    @Schema(description = "대 카테고리 목록", required = true)
    private List<Integer> lcateList;

    @Schema(description = "중 카테고리 목록", required = true)
    private List<Integer> mcateList;

    @Schema(description = "소 카테고리 목록", required = true)
    private List<Integer> scateList;

    @Schema(description = "상세 카테고리 목록", required = true)
    private List<Integer> dcateList;

    @Schema(description = "npu/rpu 전용상품 포함여부", required = true)
    private boolean containNpuRpu;

    @Schema(description = "플랫폼", required = true)
    private String platform;
}