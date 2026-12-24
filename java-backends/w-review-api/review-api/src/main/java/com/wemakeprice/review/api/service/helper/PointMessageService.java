package com.wemakeprice.review.api.service.helper;

import com.wemakeprice.review.api.config.properties.PointProperties;
import java.io.Serializable;
import java.text.DecimalFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 포인트 API 관련 메시지 제공.
 */
@Component
public class PointMessageService implements Serializable {
    private static final long serialVersionUID = -1818998633385093984L;

    @Autowired
    private PointProperties pointProperties;

    private DecimalFormat decimalFormat = new DecimalFormat("#,###");

    /**
     * 구매후기 작성 시 최소 포인트 적립 가능 금액 미만이 아니고 상품당 포토후기 선착순이 아닐 경우 나오는 가이드 문구 PC 용
     * TODO 사용하는 곳의 소스 정리할 것
     */
    public String getReviewRegistPointPcGuide() {
        return "<i class=\"ico\"></i>구매후기 등록 시 <em>" + pointProperties.getReviewRegistPoint() + "P</em> 지급!";
    }

}