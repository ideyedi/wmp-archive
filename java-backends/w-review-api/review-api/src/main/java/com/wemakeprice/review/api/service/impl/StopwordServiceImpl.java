package com.wemakeprice.review.api.service.impl;

import com.wemakeprice.review.api.service.ApiService;
import com.wemakeprice.review.api.service.StopwordService;
import com.wemakeprice.review.api.util.EmojiUtils;
import com.wemakeprice.review.api.util.ReviewStringUtils;
import com.wemakeprice.review.dto.model.StopwordModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class StopwordServiceImpl implements StopwordService {

    @PostConstruct
    public void DialogServiceImpl() {
        setStopWordList();
    }

    @Autowired
    private ApiService apiService;

    // 금지어 캐시 용도.
    private static List<StopwordModel> STOPWORD_LIST = new ArrayList<>();

    // 금지어 리스트 마지막 수정 일시 저장.
    private static Long STOPWORD_UPDATE = null;

    // 금지어 리스트 갱신 주기. 초 단위
    private static Long STOPWORD_UPDATE_DIFF = 60L * 10L;

    /**
     * 25 번째 글자 내에서 문구의 반복이 5번 이상 되는 것 체크한다.
     * 반복되는 문자는 1글자 이상 5글자 이하 문구.
     *
     * @param checkStr
     * @return
     */
    @Override
    public boolean isDuplicateDialog(String checkStr) {
        String content = EmojiUtils.remove(checkStr).trim();
        // 5자 이내일 경우 체크할 필요없음.
        if (content.length() < 5) {
            return false;
        }

        // 정방향 25자 체크
        if (ReviewStringUtils.doubleCheck(content.substring(0, content.length() > 25 ? 25 : content.length()))) {
            log.debug("DUPLICATE DIALOG DIRECT - <{}>", StringUtils.isEmpty(content) ? "empty" : content);
            return true;
        }
        // 역방향 25자 체크
        if (ReviewStringUtils.doubleCheck(ReviewStringUtils.reverse(content).substring(0, content.length() > 25 ? 25 : content.length()))) {
            log.debug("DUPLICATE DIALOG REDIRECT - <{}>", StringUtils.isEmpty(content) ? "empty" : content);
            return true;
        }
        return false;
    }

    /**
     * 금칙어가 포함된 문자열은 '*' 로 치환한다.
     *
     * @param content
     * @return
     */
    @Override
    public String replaceStopWord(String content) {
        updateStopWord();

        for (StopwordModel word : STOPWORD_LIST) {
            StringBuilder xx = new StringBuilder("");
            int len = word.getKeyword().length();
            for (int i = 0; i < len; i++) {
                xx.append("*");
            }
            content = content.replaceAll(word.getKeyword(), xx.toString());
        }
        return content;
    }

    @Override
    public List<StopwordModel> getStopWordList() {
        updateStopWord();

        return STOPWORD_LIST;
    }

    private void updateStopWord() {
        Long curUnixTime = System.currentTimeMillis() / 1000L;
        if (ObjectUtils.isEmpty(STOPWORD_UPDATE)) {
            STOPWORD_UPDATE = System.currentTimeMillis() / 1000L;
        }
        // 마지막 업데이트 시간과의 차이.
        Long lastUpdateTimeDiff = curUnixTime - STOPWORD_UPDATE;

        if (lastUpdateTimeDiff > STOPWORD_UPDATE_DIFF) {
            setStopWordList();
        }
    }

    /**
     * 금칙어 목록 캐시 설정.
     */
    private void setStopWordList() {
        List<StopwordModel> wordBanList = apiService.getWordBanList();
        if (ObjectUtils.isEmpty(wordBanList)) {
            log.warn("GET STOP WORD FAIL!");
            STOPWORD_UPDATE = System.currentTimeMillis() / 1000L;
        } else {
            STOPWORD_LIST = wordBanList;
            STOPWORD_UPDATE = System.currentTimeMillis() / 1000L;
        }
    }
}
