package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReviewAdminListPo {
    private List<ReviewAdminPo> list;
    private PcPaging paging;
}
