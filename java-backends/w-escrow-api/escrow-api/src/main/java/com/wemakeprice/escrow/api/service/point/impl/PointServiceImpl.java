package com.wemakeprice.escrow.api.service.point.impl;

import com.wemakeprice.escrow.api.core.gateway.ResourceClientWrapper;
import com.wemakeprice.escrow.api.service.point.PointService;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.point.PointSmsAuth;
import com.wemakeprice.escrow.common.dto.response.ApiName;
import com.wemakeprice.escrow.common.dto.user.UserPoint;
import com.wemakeprice.green.web.client.model.ResponseObject;
import com.wmp.point.adapter.support.WdsPointAdapter;
import com.wmp.point.adapter.support.WdsPointAdapterImpl;
import com.wmp.point.dto.PointBalanceDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

/**
 * Created by escrow on 2017. 7. 27..
 */
@Service("PointService")
public class PointServiceImpl implements PointService {

    @Autowired
    private ResourceClientWrapper resourceClientWrapper;

    @Override
    public UserPoint getUserPoint(String mid) throws Exception {
        WdsPointAdapter pointAdapter = new WdsPointAdapterImpl(Constants.WDS);
        PointBalanceDTO pointBalanceDTO = pointAdapter.getCurrent(String.valueOf(mid));
        return UserPoint.create(pointBalanceDTO.getUserId(), pointBalanceDTO.getTotalPrice(), pointBalanceDTO.getCashPrice(), pointBalanceDTO.getFreePrice());
    }


    /**
     * 포인트 5회이상 사용 여부 체크
     *
     * @return
     * @throws Exception
     */
    @Override
    public Boolean needPointSmsAuth(String mid) throws Exception {
        PointSmsAuth pointSmsAuth = new PointSmsAuth();
        pointSmsAuth.setCheckCount(4);//4회초과건에 대해서 체크를 하므로 5회이상 사용 여부 체크를 함.
        pointSmsAuth.setServiceType(Constants.WDS);
        pointSmsAuth.setUserId(mid);

        ResponseObject<Boolean> responseObject = resourceClientWrapper.postForResponseObject("pointApi", pointSmsAuth,
                ApiName.NEED_POINT_SMS_AUTHENETICATION.getPath(),
                new ParameterizedTypeReference<ResponseObject<Boolean>>() {
                });
        return responseObject.getData();
    }
}
