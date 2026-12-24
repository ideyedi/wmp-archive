package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.escrow.api.service.common.CommonMngCodeService;
import com.wemakeprice.escrow.common.dto.common.MngCode;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.RefundBankCodeResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Service
@RequiredArgsConstructor
public class RefundBankCodeFinder {
    private final CommonMngCodeService commonMngCodeService;
    private final RefundBankCodeResponseConverter converter;

    public List<RefundBankCodeResponse> find() throws Exception {
        List<MngCode> mngCodeList = commonMngCodeService.selectMngCodeByGmcCd(MngCode.createBank());

        if (CollectionUtils.isEmpty(mngCodeList)) {
            return Collections.emptyList();
        }

        return mngCodeList.stream()
                .map(converter)
                .collect(Collectors.toList());
    }
}
