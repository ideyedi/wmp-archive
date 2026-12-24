package com.wemakeprice.review.dto.model;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.Api;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by we on 2016. 8. 14..
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Api("어드민 구매후기 히스토리 팝업 리스트 뷰")
public class ReviewAdminRegistedHistoryView extends DefaultJsonView implements Serializable{
    private static final long serialVersionUID = 2274323926991590158L;

    private List<ReviewStatusHistory> data;
}
