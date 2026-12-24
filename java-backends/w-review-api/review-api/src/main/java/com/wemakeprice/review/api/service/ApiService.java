package com.wemakeprice.review.api.service;

import com.wemakeprice.review.dto.model.OptionListParam;
import com.wemakeprice.review.dto.model.StopwordModel;
import com.wemakeprice.review.dto.model.front.OptionData;

import java.util.List;

public interface ApiService {

    //금지단어 가져오기
    List<StopwordModel> getWordBanList();

    /**
     * <p>
     * 임의의 주문건에 대한 옵션 정보를 조회.
     * </p>
     *
     * @param optionListParam
     * @param isIncludeTextOption 텍스트 옵션도 포함 할 것인지에 대한 플래그 값.
     * @return
     */
    OptionData getOptionData(OptionListParam optionListParam, boolean isIncludeTextOption);

}
