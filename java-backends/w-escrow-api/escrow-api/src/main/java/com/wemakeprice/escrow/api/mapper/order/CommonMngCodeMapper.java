package com.wemakeprice.escrow.api.mapper.order;


import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.common.MngCode;
import com.wemakeprice.escrow.common.dto.common.MngCodeResponse;

import java.util.List;


/**
 * Created by dhyoo on 2017. 8. 25..
 */
@EscrowMasterConnection
public interface CommonMngCodeMapper {

    //공통코드로 찾기
    List<MngCode> selectMngCodeByGmcCd(MngCode mngCode);

    //공통코드 리스트로 찾기
    List<MngCode> selectMngCodeByGmcCdList(MngCodeResponse mngCodeResponse);

    //상세코드로 찾기
    List<MngCode> selectMngCodeByMcCd(MngCode mngCode);


}