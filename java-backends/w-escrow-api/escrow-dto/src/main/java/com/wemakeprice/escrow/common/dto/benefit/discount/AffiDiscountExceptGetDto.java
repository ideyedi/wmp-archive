package com.wemakeprice.escrow.common.dto.benefit.discount;

import lombok.Data;

@Data
public class AffiDiscountExceptGetDto {
	private long seq=0;
	private String exceptCd;
	private String exceptNm;
	private String regDt;
	private String regId;
	private String regNm;
}
