package com.wemakeprice.escrow.api.service.benefit.order;


import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
@ApiModel("Response Entity > ResponseResult Entity")
public class ResponseResult {

	@ApiModelProperty(value = "결과코드", required = true)
	private String returnCode = "0";
	@ApiModelProperty(value = "결과메세지", required = true)
	private String returnMsg;
	@JsonInclude(JsonInclude.Include.NON_NULL)
	@ApiModelProperty(value = "결과Key")
	private String returnKey;
	@JsonInclude(JsonInclude.Include.NON_NULL)
	@ApiModelProperty(value = "결과개수")
	private int returnCnt;
}
