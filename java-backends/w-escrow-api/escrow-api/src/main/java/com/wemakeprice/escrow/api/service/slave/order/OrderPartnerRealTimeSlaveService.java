package com.wemakeprice.escrow.api.service.slave.order;

import com.wemakeprice.escrow.api.mapper.order.OrderPartnerStockMappingMapper;
import com.wemakeprice.escrow.api.mapper.order.OrderPartnerStockMappingSlaveMapper;
import com.wemakeprice.escrow.common.dto.realtime.PartnerStockMapping;

import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderPartnerRealTimeSlaveService {

    private final OrderPartnerStockMappingMapper orderPartnerStockMappingMapper;
    private final OrderPartnerStockMappingSlaveMapper orderPartnerStockMappingSlaveMapper;

    public List<PartnerStockMapping> selectOrderRealTimeMappingUrl(List<String> partnerIdList) {
        if (CollectionUtils.isEmpty(partnerIdList)) {
            return Collections.emptyList();
        }

        List<PartnerStockMapping> partnerStockMappingList;
        try {
            partnerStockMappingList = orderPartnerStockMappingSlaveMapper.selectSlaveOrderRealTimeMappingUrl(partnerIdList);
        } catch (Exception e) {
            log.error("selectOrderRealTimeMappingUrl slave error partnerIdList[{}]", partnerIdList, e);
            partnerStockMappingList = orderPartnerStockMappingMapper.selectOrderRealTimeMappingUrl(partnerIdList);
        }

        return partnerStockMappingList;
    }
}
