package com.wemakeprice.escrow.api.service.order.impl;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.mapper.order.OrderSetManageMapper;
import com.wemakeprice.escrow.api.mapper.order.OrderSetManageSlaveMapper;
import com.wemakeprice.escrow.api.service.order.OrderSetManageService;
import com.wemakeprice.escrow.common.dto.order.manage.OrderSetManage;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@RequiredArgsConstructor
@Service("OrderSetManageService")
public class OrderSetManageServiceImpl implements OrderSetManageService {

    private final OrderSetManageMapper orderSetManageMapper;
    private final OrderSetManageSlaveMapper orderSetManageSlaveMapper;

    @Override
    public OrderSetManage selectOrderSetManage(OrderSetManage orderSetManage) {

        if (orderSetManage == null) {
            throw new InvalidRequestParameterException(EscrowApiResult.INVALID_REQUEST_PARAMETER);
        }

        try {
            return orderSetManageSlaveMapper.selectOrderSetManage(orderSetManage);
        } catch (Exception e) {
            log.error("selectOrderSetManage error:", e);
            return orderSetManageMapper.selectOrderSetManage(orderSetManage);
        }
    }

    @Override
    public List<OrderSetManage> selectOrderSetManageList(List<String> setCdList) {

        if (StringUtils.isEmpty(setCdList)) {
            throw new InvalidRequestParameterException(EscrowApiResult.INVALID_REQUEST_PARAMETER);
        }

        try {
            return orderSetManageSlaveMapper.selectOrderSetManageList(setCdList);
        } catch (Exception e) {
            log.error("selectOrderSetManageList error:", e);
            return orderSetManageMapper.selectOrderSetManageList(setCdList);
        }
    }

}
