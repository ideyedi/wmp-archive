package com.wemakeprice.escrow.common.dto.benefit.discount;

import lombok.Data;

@Data
public class AffiDiscountExceptSearchGetDto {
	private String schStartDt;
	private String schEndDt;
	private String schType;
	private String schValue;
}
