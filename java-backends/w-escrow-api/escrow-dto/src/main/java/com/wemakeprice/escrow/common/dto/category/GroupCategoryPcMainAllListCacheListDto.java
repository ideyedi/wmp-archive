package com.wemakeprice.escrow.common.dto.category;

import lombok.Data;

import java.util.List;

/**
 * Created by hoons on 2017. 9. 22..
 */
@Data
public class GroupCategoryPcMainAllListCacheListDto {
    private Long gcateCd;
    private String gcateNm;
    private List<GroupLargeCategoryCacheDto> lcateList;
}
