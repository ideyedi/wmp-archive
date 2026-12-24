package com.wemakeprice.escrow.api.service.order.impl;

import com.wemakeprice.escrow.api.mapper.order.OrderMemberExtInfoMapper;
import com.wemakeprice.escrow.api.mapper.order.OrderMemberExtInfoSelectMapper;
import com.wemakeprice.escrow.api.service.order.OrderMemberExtService;
import com.wemakeprice.escrow.common.dto.order.OrderMemberExtInfo;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service("OrderMemberExtService")
public class OrderMemberExtServiceImpl implements OrderMemberExtService {

    @Autowired
    @SuppressWarnings("all")
    private OrderMemberExtInfoMapper orderMemberExtInfoMapper;

    @Autowired
    @SuppressWarnings("all")
    private OrderMemberExtInfoSelectMapper orderMemberExtInfoSelectMapper;

    /**
     * 주문 회원 확장 테이블 생성
     * @param orderMemberExtInfo
     * @return
     * @throws Exception
     */
    public int createOrderMemberExtInfo(OrderMemberExtInfo orderMemberExtInfo) throws Exception {
        orderMemberExtInfo.setRegDt(DateTimeUtils.getToday());
        orderMemberExtInfo.setChgDt(DateTimeUtils.getToday());

        return orderMemberExtInfoMapper.createOrderMemberExtInfo(orderMemberExtInfo);
    }

    /**
     * 주문 회원 확장 테이블 조회
     * @param mid
     * @return
     */
    public OrderMemberExtInfo getOrderMemberExtInfo(@Param("mid") long mid) {
        OrderMemberExtInfo orderMemberExtInfo = new OrderMemberExtInfo();
        try {
            orderMemberExtInfo = orderMemberExtInfoSelectMapper.selectOrderMemberExtInfo(mid);
        } catch (Exception e) {
            log.error("getOrderMemberExtInfo - ", e);
        }
        return orderMemberExtInfo;
    }
}
