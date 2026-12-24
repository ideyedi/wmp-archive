package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class ReviewAdminReportPo {
    private List<ReviewReport> reportList;

    private PcPaging paging;

}
