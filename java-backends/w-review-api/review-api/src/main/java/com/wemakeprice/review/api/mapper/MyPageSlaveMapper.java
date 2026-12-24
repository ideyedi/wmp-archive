package com.wemakeprice.review.api.mapper;

import com.wemakeprice.review.api.config.db.annotation.SlaveConnection;
import com.wemakeprice.review.dto.model.BlindStatusDto;
import com.wemakeprice.review.dto.model.ReviewDashBoard;

/**
 * Created by KwakJaeeun on 2016. 8. 23..
 */
@SlaveConnection
public interface MyPageSlaveMapper {

    /**
     * 마이페이지 > 구매후기 중 블라인드 데이터의 경우
     * 블라인드 사유, 블라인드 일시를 반환
     *
     * @param reviewSeq
     * @return
     */
    BlindStatusDto getLastBlindReason(long reviewSeq);

    /**
     * 한달동안 작성한 후기 건수, 좋아요 건수
     * @param mId
     * @return 구매후기 작성한 후기 건수, 좋아요 건수
     */
    ReviewDashBoard selectReviewMonthCount(long mId);

}
