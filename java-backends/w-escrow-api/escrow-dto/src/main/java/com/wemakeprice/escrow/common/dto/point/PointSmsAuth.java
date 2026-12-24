package com.wemakeprice.escrow.common.dto.point;

import lombok.Getter;
import lombok.Setter;

/**
 *
 * 포인트 SMS인증 필요여부 데이터
 */
@Getter
@Setter
public class PointSmsAuth {
    // 체크하려는 횟수 0값이면 기존 정의한대로 5회를 체크함.
    private int checkCount;
    // 2.0 포인트 서비스 타입 코드
    private String serviceType;
    //입력하지 않으면 현재 일시를 기준으로 앞의 1시간 체크, 입력일시가 있으면 이를 기준으로 1시간 전 체크 (yyyy-MM-dd HH:mm:ss) 형식
    private String standardDt;
    // mid
    private String userId;
}
