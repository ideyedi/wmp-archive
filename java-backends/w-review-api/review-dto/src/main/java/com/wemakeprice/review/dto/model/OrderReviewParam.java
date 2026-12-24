package com.wemakeprice.review.dto.model;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.Api;
import lombok.Data;

/**
 * Created by we on 2016. 8. 9..
 */
@Data
@Api("구매후기 작성 이력 확인용 파람")
public class OrderReviewParam implements Serializable{
    private static final long serialVersionUID = 7003834422494029942L;

    private List<Long> list;

    private Long mId;
}
