package com.wemakeprice.review.api.service.impl;

import com.wemakeprice.review.api.exception.SpecNotAllowException;
import com.wemakeprice.review.api.mapper.MyPageSlaveMapper;
import com.wemakeprice.review.api.service.DefaultMyPageService;
import com.wemakeprice.review.api.service.ReviewService;
import com.wemakeprice.review.dto.model.MyPageListParam;
import com.wemakeprice.review.dto.model.ReviewDashBoard;
import com.wemakeprice.review.dto.model.ReviewInfoDto;
import com.wemakeprice.review.dto.model.ReviewSnsInfoParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class DefaultMyPageServiceImpl implements DefaultMyPageService {

    @Autowired
    private MyPageSlaveMapper myPageSlaveMapper;

    @Autowired
    private ReviewService reviewService;

    /**
     * List<OptionData> 를 받아서 optNo List<Long>를 만들어 반환.
     * 포인트 적립 여부에 따라 실행 결과를 분기할 경우 사용.
     *
     * @param mId              로그인 한 구매회원의 mid
     * @param optNoIntervalDay 동일상품 동일옵션일 경우 구매후기 제한하게 될 제한 일자. 현재는 10일.
     * @return 구매한 상품의 옵션 번호 목록. 포인트 적립이 적용되지 않은 경우 빈 목록이 반환됨.
     */
    protected List<Long> getOptNoListForPoint(long mId, int optNoIntervalDay) {
        // 포인트 적립을 사용하지 않을 경우 빈 값 반환.
        return new ArrayList<>();
    }

    /**
     * 마이페이지 > 구매후기 관련 건수 조회<p>
     * - 이번 달 작성한 구매후기 개수<br>
     * - 이번 달 좋아요 받은 개수<br>
     *
     * @param mid {@link MyPageListParam}
     */
    protected ReviewDashBoard getReviewDashBoard(long mid) {
        return myPageSlaveMapper.selectReviewMonthCount(mid);
    }

    /**
     * 구매후기 상세정보 및 대시보드를 구성하는 정보 반환.
     * references: MobileMyPageServiceImpl(모바일용), MyPageServiceImpl(PC/MWEB용)
     *
     * @param reviewSnsInfoParam
     * @return {@link ReviewInfoDto}
     */
    public ReviewInfoDto getMyPageReviewInfo(ReviewSnsInfoParam reviewSnsInfoParam) {

        // 구매후기 상세 정보
        ReviewInfoDto reviewInfoDto = reviewService.getReviewInfoDtoForMyPage(reviewSnsInfoParam);

        // 로그인 한 사용자와 구매후기 작성자가 동일하지 않으면 에러 반환
        if (!reviewInfoDto.getReviewMId().equals(reviewSnsInfoParam.getMId())) {
            throw new SpecNotAllowException("본인이 작성한 구매후기만 조회 가능합니다.");
        }

        // 대시보드 구성 정보
        ReviewDashBoard reviewDashBoard = getReviewDashBoard(reviewSnsInfoParam.getMId());
        reviewInfoDto.setReviewDashBoard(reviewDashBoard);

        return reviewInfoDto;
    }
}
