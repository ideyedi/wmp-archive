package com.wemakeprice.review.api.service;

import com.wemakeprice.review.dto.model.StopwordModel;

import java.util.List;

/**
 * 문구 체크 시에 사용할 내용들이 들어갈 서비스.
 * Created by we on 2016. 8. 2..
 */
public interface StopwordService {
    /**
     * 2자 이상 중복 문자가 포함된 내용인지 체크하여 boolean 반환.
     *
     * @param content
     * @return
     */
    boolean isDuplicateDialog(String content);

    /**
     * 금지 단어가 포함되어 있으면 금지단어 길이만큼 * 으로 바꾸어 주는 함수.
     *
     * @param content
     * @return
     */
    String replaceStopWord(String content);

    List<StopwordModel> getStopWordList();
}
