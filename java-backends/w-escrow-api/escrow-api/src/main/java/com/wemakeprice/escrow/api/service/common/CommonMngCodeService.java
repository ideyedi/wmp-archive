package com.wemakeprice.escrow.api.service.common;

import com.wemakeprice.escrow.api.mapper.order.CommonMngCodeMapper;
import com.wemakeprice.escrow.common.dto.common.MngCode;
import com.wemakeprice.escrow.common.dto.common.MngCodeResponse;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Created by dhyoo on 2017. 8. 25..
 */
@RequiredArgsConstructor
@Service
public class CommonMngCodeService {

    private final CommonMngCodeMapper commonMngCodeMapper;

    /**
     * 공통코드로 찾기
     */
    public List<MngCode> selectMngCodeByGmcCd(MngCode mngCode) {
        return commonMngCodeMapper.selectMngCodeByGmcCd(mngCode);
    }

    /**
     * 공통코드 리스트로 찾기
     */
    public List<MngCode> selectMngCodeByGmcCdList(MngCodeResponse mngCodeResponse) {
        return commonMngCodeMapper.selectMngCodeByGmcCdList(mngCodeResponse);
    }

    /**
     * 상세코드로 찾기
     */
    public List<MngCode> selectMngCodeByMcCd(MngCode mngCode) {
        return commonMngCodeMapper.selectMngCodeByMcCd(mngCode);
    }
}


