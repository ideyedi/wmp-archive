package com.wemakeprice.escrow.common.dto.external;

import com.wemakeprice.escrow.common.dto.BaseModel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by dhyoo on 2018- 5- 25.
 */
@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "IOS 심사버전 관리")
public class AppExamination extends BaseModel {

    @ApiModelProperty(notes = "심사버전", required = true)
    private String appVer;
    @ApiModelProperty(notes = "사용여부", required = false)
    private String useYn;
}
