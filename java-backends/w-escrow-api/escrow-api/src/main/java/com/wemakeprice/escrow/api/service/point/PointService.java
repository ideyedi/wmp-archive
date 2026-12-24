package com.wemakeprice.escrow.api.service.point;

import com.wemakeprice.escrow.common.dto.user.UserPoint;

/**
 * Created by hoons on 2017. 7. 27..
 */
public interface PointService {

    UserPoint getUserPoint(String mid) throws Exception;

    Boolean needPointSmsAuth(String mid) throws Exception;
}