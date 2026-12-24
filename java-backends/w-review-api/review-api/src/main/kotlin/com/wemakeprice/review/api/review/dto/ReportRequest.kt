package com.wemakeprice.review.api.review.dto

import com.wemakeprice.review.common.enums.Review20ReportType
import io.swagger.annotations.ApiModelProperty

data class ReportRequest(
        @ApiModelProperty(notes = "신고 사유", required = true)
        var reportType: Review20ReportType,

        @ApiModelProperty(notes = "신고 내용", required = true)
        var comment: String
)