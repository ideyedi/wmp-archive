package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowSlaveConnection;
import com.wemakeprice.escrow.common.dto.admin.VbankFailListGetDto;
import com.wemakeprice.escrow.common.dto.admin.VbankFailListSetDto;

import java.util.List;

@EscrowSlaveConnection
public interface AdminSlaveMapper {
    List<VbankFailListGetDto> selectVbankNotiFailList(VbankFailListSetDto vbankFailListSetDto);
}
